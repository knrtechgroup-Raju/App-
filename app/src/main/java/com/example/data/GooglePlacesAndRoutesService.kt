package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class PlaceQuickCategory(val label: String, val googlePlaceType: String, val osmTagQuery: String) {
    PARKS("Parks & Trails", "park", """["leisure"="park"]"""),
    HOSPITALS("Hospitals", "hospital", """["amenity"="hospital"]"""),
    POLICE("Police", "police", """["amenity"="police"]"""),
    PHARMACY("Pharmacy", "pharmacy", """["amenity"="pharmacy"]"""),
    TEMPLES("Temples", "hindu_temple", """["amenity"="place_of_worship"]""")
}

enum class RouteTravelMode(val label: String, val googleMode: String, val osrmProfile: String) {
    WALK("Walk Route", "WALK", "foot"),
    DRIVE("Drive Route", "DRIVE", "driving")
}

data class GooglePlaceItem(
    val id: String,
    val name: String,
    val address: String,
    val categoryLabel: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double? = null,
    val distanceMeters: Int = 0
)

data class PlacesSearchResult(
    val places: List<GooglePlaceItem>,
    val sourceLabel: String,
    val usedGoogleApi: Boolean
)

data class RouteStepInstruction(
    val instruction: String,
    val distanceMeters: Int
)

data class ComputedRouteResult(
    val destinationName: String,
    val points: List<GpsPoint>,
    val distanceMeters: Int,
    val durationSeconds: Int,
    val steps: List<RouteStepInstruction>,
    val sourceLabel: String,
    val usedGoogleApi: Boolean
)

data class PlacePinMarker(
    val id: String,
    val name: String,
    val subtitle: String,
    val latitude: Double,
    val longitude: Double,
    val isSelectedDestination: Boolean = false
)

/**
 * Integrates Google Places API (New) and Google Routes API (v2) using BuildConfig.MAPS_API_KEY
 * configured via AI Studio Secrets, with automatic OpenStreetMap Nominatim + OSRM Walking Route fallback
 * when MAPS_API_KEY is not yet provided.
 */
object GooglePlacesAndRoutesService {

    fun isGoogleMapsKeyConfigured(): Boolean {
        val key = BuildConfig.MAPS_API_KEY.trim()
        return key.isNotEmpty() && !key.contains("DEFAULT_VALUE", ignoreCase = true)
    }

    suspend fun searchPlaces(
        query: String,
        nearLat: Double,
        nearLng: Double
    ): PlacesSearchResult = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isBlank()) {
            return@withContext PlacesSearchResult(
                places = emptyList(),
                sourceLabel = "Enter a place name to search",
                usedGoogleApi = false
            )
        }

        if (isGoogleMapsKeyConfigured()) {
            val googleResult = callGoogleTextSearch(clean, nearLat, nearLng)
            if (googleResult != null && googleResult.isNotEmpty()) {
                return@withContext PlacesSearchResult(
                    places = googleResult,
                    sourceLabel = "Google Places API",
                    usedGoogleApi = true
                )
            }
        }

        val osmPlaces = searchOsmNominatim(clean, nearLat, nearLng)
        PlacesSearchResult(
            places = osmPlaces,
            sourceLabel = if (isGoogleMapsKeyConfigured()) "OSM Fallback" else "OpenStreetMap Places (Add MAPS_API_KEY in Secrets for Google Places)",
            usedGoogleApi = false
        )
    }

    suspend fun searchNearbyPlaces(
        category: PlaceQuickCategory,
        lat: Double,
        lng: Double
    ): PlacesSearchResult = withContext(Dispatchers.IO) {
        if (isGoogleMapsKeyConfigured()) {
            val googleNearby = callGoogleNearbySearch(category, lat, lng)
            if (googleNearby != null && googleNearby.isNotEmpty()) {
                return@withContext PlacesSearchResult(
                    places = googleNearby,
                    sourceLabel = "Google Places Nearby API",
                    usedGoogleApi = true
                )
            }
        }

        val osmNearby = fetchOverpassCategoryNearby(category, lat, lng)
        PlacesSearchResult(
            places = osmNearby,
            sourceLabel = if (isGoogleMapsKeyConfigured()) "OSM Nearby Fallback" else "OpenStreetMap Nearby (Add MAPS_API_KEY in Secrets for Google Places)",
            usedGoogleApi = false
        )
    }

    suspend fun computeRoute(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double,
        destinationName: String,
        travelMode: RouteTravelMode
    ): ComputedRouteResult = withContext(Dispatchers.IO) {
        if (isGoogleMapsKeyConfigured()) {
            val googleRoute = callGoogleComputeRoutes(
                originLat = originLat,
                originLng = originLng,
                destLat = destLat,
                destLng = destLng,
                destinationName = destinationName,
                travelMode = travelMode
            )
            if (googleRoute != null && googleRoute.points.size >= 2) {
                return@withContext googleRoute
            }
        }

        val osrmRoute = callOsrmRoute(
            originLat = originLat,
            originLng = originLng,
            destLat = destLat,
            destLng = destLng,
            destinationName = destinationName,
            travelMode = travelMode
        )
        if (osrmRoute != null && osrmRoute.points.size >= 2) {
            return@withContext osrmRoute
        }

        // Direct straight-line fallback if offline or both APIs unreachable
        val directDist = haversineMeters(originLat, originLng, destLat, destLng)
        val speedMps = if (travelMode == RouteTravelMode.WALK) 1.35 else 8.5
        ComputedRouteResult(
            destinationName = destinationName,
            points = listOf(GpsPoint(originLat, originLng), GpsPoint(destLat, destLng)),
            distanceMeters = directDist,
            durationSeconds = (directDist / speedMps).roundToInt().coerceAtLeast(60),
            steps = listOf(RouteStepInstruction("Head toward $destinationName", directDist)),
            sourceLabel = "Direct Path Estimate",
            usedGoogleApi = false
        )
    }

    private fun callGoogleTextSearch(query: String, lat: Double, lng: Double): List<GooglePlaceItem>? {
        return runCatching {
            val payload = JSONObject().apply {
                put("textQuery", query)
                put("maxResultCount", 8)
                put(
                    "locationBias",
                    JSONObject().put(
                        "circle",
                        JSONObject()
                            .put("center", JSONObject().put("latitude", lat).put("longitude", lng))
                            .put("radius", 15000.0)
                    )
                )
            }
            val conn = (URL("https://places.googleapis.com/v1/places:searchText").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 7000
                readTimeout = 7000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Goog-Api-Key", BuildConfig.MAPS_API_KEY)
                setRequestProperty(
                    "X-Goog-FieldMask",
                    "places.id,places.displayName,places.formattedAddress,places.location,places.primaryTypeDisplayName,places.rating"
                )
            }
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return null
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            parseGooglePlacesJson(body, lat, lng)
        }.getOrNull()
    }

    private fun callGoogleNearbySearch(category: PlaceQuickCategory, lat: Double, lng: Double): List<GooglePlaceItem>? {
        return runCatching {
            val payload = JSONObject().apply {
                put("includedTypes", JSONArray().put(category.googlePlaceType))
                put("maxResultCount", 8)
                put(
                    "locationRestriction",
                    JSONObject().put(
                        "circle",
                        JSONObject()
                            .put("center", JSONObject().put("latitude", lat).put("longitude", lng))
                            .put("radius", 6000.0)
                    )
                )
            }
            val conn = (URL("https://places.googleapis.com/v1/places:searchNearby").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 7000
                readTimeout = 7000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Goog-Api-Key", BuildConfig.MAPS_API_KEY)
                setRequestProperty(
                    "X-Goog-FieldMask",
                    "places.id,places.displayName,places.formattedAddress,places.location,places.primaryTypeDisplayName,places.rating"
                )
            }
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return null
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            parseGooglePlacesJson(body, lat, lng)
        }.getOrNull()
    }

    private fun parseGooglePlacesJson(raw: String, originLat: Double, originLng: Double): List<GooglePlaceItem> {
        val root = JSONObject(raw)
        val arr = root.optJSONArray("places") ?: return emptyList()
        val list = mutableListOf<GooglePlaceItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val loc = obj.optJSONObject("location") ?: continue
            val pLat = loc.optDouble("latitude", Double.NaN)
            val pLng = loc.optDouble("longitude", Double.NaN)
            if (pLat.isNaN() || pLng.isNaN()) continue

            val name = obj.optJSONObject("displayName")?.optString("text").orEmpty().ifBlank { "Place" }
            val address = obj.optString("formattedAddress").ifBlank { "Nearby location" }
            val category = obj.optJSONObject("primaryTypeDisplayName")?.optString("text").orEmpty().ifBlank { "Place" }
            val rating = if (obj.has("rating")) obj.optDouble("rating") else null
            val dist = haversineMeters(originLat, originLng, pLat, pLng)
            list.add(
                GooglePlaceItem(
                    id = obj.optString("id").ifBlank { "gplace_$i" },
                    name = name,
                    address = address,
                    categoryLabel = category,
                    latitude = pLat,
                    longitude = pLng,
                    rating = rating,
                    distanceMeters = dist
                )
            )
        }
        return list.sortedBy { it.distanceMeters }
    }

    private fun callGoogleComputeRoutes(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double,
        destinationName: String,
        travelMode: RouteTravelMode
    ): ComputedRouteResult? {
        return runCatching {
            val payload = JSONObject().apply {
                put(
                    "origin",
                    JSONObject().put(
                        "location",
                        JSONObject().put("latLng", JSONObject().put("latitude", originLat).put("longitude", originLng))
                    )
                )
                put(
                    "destination",
                    JSONObject().put(
                        "location",
                        JSONObject().put("latLng", JSONObject().put("latitude", destLat).put("longitude", destLng))
                    )
                )
                put("travelMode", travelMode.googleMode)
                if (travelMode == RouteTravelMode.DRIVE) {
                    put("routingPreference", "TRAFFIC_AWARE")
                }
                put("computeAlternativeRoutes", false)
                put("languageCode", "en-US")
                put("units", "METRIC")
            }

            val conn = (URL("https://routes.googleapis.com/directions/v2:computeRoutes").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Goog-Api-Key", BuildConfig.MAPS_API_KEY)
                setRequestProperty(
                    "X-Goog-FieldMask",
                    "routes.distanceMeters,routes.duration,routes.polyline.encodedPolyline,routes.legs.steps.navigationInstruction,routes.legs.steps.distanceMeters"
                )
            }
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return null
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val root = JSONObject(body)
            val routeObj = root.optJSONArray("routes")?.optJSONObject(0) ?: return null
            val distanceMeters = routeObj.optInt("distanceMeters", 0)
            val durationStr = routeObj.optString("duration", "0s").removeSuffix("s")
            val durationSec = durationStr.toDoubleOrNull()?.roundToInt() ?: 0
            val encoded = routeObj.optJSONObject("polyline")?.optString("encodedPolyline").orEmpty()
            val points = decodeGooglePolyline(encoded)
            if (points.size < 2) return null

            val stepsList = mutableListOf<RouteStepInstruction>()
            val legSteps = routeObj.optJSONArray("legs")?.optJSONObject(0)?.optJSONArray("steps")
            if (legSteps != null) {
                for (i in 0 until legSteps.length()) {
                    val st = legSteps.optJSONObject(i) ?: continue
                    val instr = st.optJSONObject("navigationInstruction")?.optString("instructions").orEmpty()
                    val stDist = st.optInt("distanceMeters", 0)
                    if (instr.isNotBlank()) {
                        stepsList.add(RouteStepInstruction(instr, stDist))
                    }
                }
            }

            ComputedRouteResult(
                destinationName = destinationName,
                points = points,
                distanceMeters = distanceMeters,
                durationSeconds = durationSec,
                steps = stepsList,
                sourceLabel = "Google Routes API (${travelMode.label})",
                usedGoogleApi = true
            )
        }.getOrNull()
    }

    private fun searchOsmNominatim(query: String, originLat: Double, originLng: Double): List<GooglePlaceItem> {
        return runCatching {
            val encoded = URLEncoder.encode("$query, India", "UTF-8")
            val urlStr = "https://nominatim.openstreetmap.org/search?format=jsonv2&countrycodes=in&addressdetails=1&limit=8&q=$encoded"
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "WalkSurakshaAndroid/1.0")
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return emptyList()
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val arr = JSONArray(body)
            val list = mutableListOf<GooglePlaceItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val pLat = obj.optString("lat").toDoubleOrNull() ?: continue
                val pLng = obj.optString("lon").toDoubleOrNull() ?: continue
                val display = obj.optString("display_name").ifBlank { query }
                val parts = display.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                val title = obj.optString("name").ifBlank { parts.firstOrNull() ?: query }
                val address = parts.drop(1).take(3).joinToString(", ").ifBlank { display }
                val dist = haversineMeters(originLat, originLng, pLat, pLng)
                list.add(
                    GooglePlaceItem(
                        id = "osm_${obj.optLong("place_id", i.toLong())}",
                        name = title,
                        address = address,
                        categoryLabel = obj.optString("type").replace('_', ' ').replaceFirstChar { it.uppercase() }.ifBlank { "Place" },
                        latitude = pLat,
                        longitude = pLng,
                        rating = null,
                        distanceMeters = dist
                    )
                )
            }
            list.sortedBy { it.distanceMeters }
        }.getOrDefault(emptyList())
    }

    private fun fetchOverpassCategoryNearby(category: PlaceQuickCategory, lat: Double, lng: Double): List<GooglePlaceItem> {
        return runCatching {
            val query = String.format(
                Locale.US,
                "[out:json][timeout:10];(node%s(around:6000,%.5f,%.5f);way%s(around:6000,%.5f,%.5f););out center 12;",
                category.osmTagQuery, lat, lng,
                category.osmTagQuery, lat, lng
            )
            val conn = (URL("https://overpass-api.de/api/interpreter").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 7000
                readTimeout = 7000
                doOutput = true
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                setRequestProperty("User-Agent", "WalkSurakshaAndroid/1.0")
            }
            val bodyStr = "data=" + URLEncoder.encode(query, "UTF-8")
            conn.outputStream.use { it.write(bodyStr.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return emptyList()
            }
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val elements = JSONObject(raw).optJSONArray("elements") ?: return emptyList()
            val list = mutableListOf<GooglePlaceItem>()
            for (i in 0 until elements.length()) {
                val el = elements.optJSONObject(i) ?: continue
                val tags = el.optJSONObject("tags")
                val name = tags?.optString("name").orEmpty().ifBlank { "${category.label} Spot" }
                val center = el.optJSONObject("center")
                val pLat = center?.optDouble("lat") ?: el.optDouble("lat", Double.NaN)
                val pLng = center?.optDouble("lon") ?: el.optDouble("lon", Double.NaN)
                if (pLat.isNaN() || pLng.isNaN()) continue
                val dist = haversineMeters(lat, lng, pLat, pLng)
                val addr = listOfNotNull(
                    tags?.optString("addr:street")?.takeIf { it.isNotBlank() },
                    tags?.optString("addr:city")?.takeIf { it.isNotBlank() }
                ).joinToString(", ").ifBlank { "Within ${(dist / 1000.0).let { String.format(Locale.US, "%.1f km", it) }}" }
                list.add(
                    GooglePlaceItem(
                        id = "ov_${el.optLong("id", i.toLong())}",
                        name = name,
                        address = addr,
                        categoryLabel = category.label,
                        latitude = pLat,
                        longitude = pLng,
                        rating = null,
                        distanceMeters = dist
                    )
                )
            }
            list.sortedBy { it.distanceMeters }.take(8)
        }.getOrDefault(emptyList())
    }

    private fun callOsrmRoute(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double,
        destinationName: String,
        travelMode: RouteTravelMode
    ): ComputedRouteResult? {
        return runCatching {
            val urlStr = String.format(
                Locale.US,
                "https://router.project-osrm.org/route/v1/%s/%.5f,%.5f;%.5f,%.5f?overview=full&geometries=geojson&steps=true",
                travelMode.osrmProfile,
                originLng, originLat,
                destLng, destLat
            )
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("User-Agent", "WalkSurakshaAndroid/1.0")
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return null
            }
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val root = JSONObject(raw)
            val routeObj = root.optJSONArray("routes")?.optJSONObject(0) ?: return null
            val distanceMeters = routeObj.optDouble("distance", 0.0).roundToInt()
            val durationSeconds = routeObj.optDouble("duration", 0.0).roundToInt()
            val coordsArr = routeObj.optJSONObject("geometry")?.optJSONArray("coordinates") ?: return null

            val points = mutableListOf<GpsPoint>()
            for (i in 0 until coordsArr.length()) {
                val pair = coordsArr.optJSONArray(i) ?: continue
                val lng = pair.optDouble(0, Double.NaN)
                val lat = pair.optDouble(1, Double.NaN)
                if (!lat.isNaN() && !lng.isNaN()) {
                    points.add(GpsPoint(lat, lng))
                }
            }
            if (points.size < 2) return null

            val steps = mutableListOf<RouteStepInstruction>()
            val legSteps = routeObj.optJSONArray("legs")?.optJSONObject(0)?.optJSONArray("steps")
            if (legSteps != null) {
                for (i in 0 until legSteps.length()) {
                    val st = legSteps.optJSONObject(i) ?: continue
                    val maneuver = st.optJSONObject("maneuver")
                    val type = maneuver?.optString("type").orEmpty().replace('_', ' ').replaceFirstChar { it.uppercase() }
                    val modifier = maneuver?.optString("modifier").orEmpty()
                    val road = st.optString("name").orEmpty()
                    val stepDist = st.optDouble("distance", 0.0).roundToInt()
                    val text = buildString {
                        append(type.ifBlank { "Continue" })
                        if (modifier.isNotBlank()) append(" $modifier")
                        if (road.isNotBlank()) append(" onto $road")
                    }
                    if (stepDist > 0 || i == legSteps.length() - 1) {
                        steps.add(RouteStepInstruction(text, stepDist))
                    }
                }
            }

            ComputedRouteResult(
                destinationName = destinationName,
                points = points,
                distanceMeters = distanceMeters,
                durationSeconds = durationSeconds,
                steps = steps,
                sourceLabel = "OpenRoute Walking Fallback (${travelMode.label})",
                usedGoogleApi = false
            )
        }.getOrNull()
    }

    /**
     * Decodes a Google Encoded Polyline Algorithm Format string into GpsPoint coordinates.
     */
    fun decodeGooglePolyline(encoded: String): List<GpsPoint> {
        if (encoded.isBlank()) return emptyList()
        val poly = mutableListOf<GpsPoint>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0
            do {
                if (index >= len) break
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlat = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
            lat += dlat

            shift = 0
            result = 0
            do {
                if (index >= len) break
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            val dlng = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
            lng += dlng

            poly.add(GpsPoint(lat / 1E5, lng / 1E5))
        }
        return poly
    }

    private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).roundToInt()
    }
}
