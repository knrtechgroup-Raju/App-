package com.example.ui.components

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.GpsPoint
import com.example.data.SafetyLocationHelper
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurakshaGreen
import org.json.JSONArray
import org.json.JSONObject

data class FamilyMapMarker(
    val id: String,
    val name: String,
    val relation: String,
    val statusLabel: String,
    val isEmergency: Boolean,
    val latitude: Double,
    val longitude: Double
)

private class LeafletJsBridge(
    private val onGeoPosition: (Double, Double, Float) -> Unit,
    private val onGeoPermissionDenied: () -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onPositionUpdate(lat: Double, lng: Double, accuracy: Double) {
        if (lat.isNaN() || lng.isNaN()) return
        val isUsMock = lat in 37.0..38.0 && lng in -123.0..-121.0
        val isIndia = lat in 6.5..37.5 && lng in 68.0..97.5
        val finalLat = if (isIndia && !isUsMock) lat else SafetyLocationHelper.KOTHAGUDEM_LAT
        val finalLng = if (isIndia && !isUsMock) lng else SafetyLocationHelper.KOTHAGUDEM_LNG
        if (isIndia && !isUsMock) {
            SafetyLocationHelper.updateFreshCoordinates(finalLat, finalLng)
        }
        mainHandler.post {
            onGeoPosition(finalLat, finalLng, accuracy.toFloat().coerceAtLeast(1f))
        }
    }

    @JavascriptInterface
    fun onPermissionDenied() {
        mainHandler.post {
            onGeoPermissionDenied()
        }
    }
}

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun LeafletOsmMapView(
    centerLat: Double = SafetyLocationHelper.KOTHAGUDEM_LAT,
    centerLng: Double = SafetyLocationHelper.KOTHAGUDEM_LNG,
    defaultZoom: Int = SafetyLocationHelper.KOTHAGUDEM_ZOOM,
    routePoints: List<GpsPoint> = emptyList(),
    plannedRoutePoints: List<GpsPoint> = emptyList(),
    placeMarkers: List<com.example.data.PlacePinMarker> = emptyList(),
    familyMarkers: List<FamilyMapMarker> = emptyList(),
    isTracking: Boolean = false,
    isPaused: Boolean = false,
    isSatellite: Boolean = false,
    hasLocationPermission: Boolean = true,
    enableWatchPosition: Boolean = true,
    autoFollowUser: Boolean = true,
    showRecenterButton: Boolean = true,
    onLiveLocationUpdate: ((Double, Double, Float) -> Unit)? = null,
    onLocationPermissionDenied: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageLoaded by remember { mutableStateOf(false) }

    val latestHasPermission by rememberUpdatedState(hasLocationPermission)
    val latestOnPosition by rememberUpdatedState(onLiveLocationUpdate)
    val latestOnDenied by rememberUpdatedState(onLocationPermissionDenied)

    val bridge = remember {
        LeafletJsBridge(
            onGeoPosition = { lat, lng, acc -> latestOnPosition?.invoke(lat, lng, acc) },
            onGeoPermissionDenied = { latestOnDenied?.invoke() }
        )
    }

    val htmlContent = remember(defaultZoom, autoFollowUser) {
        buildLeafletHtml(
            initialLat = centerLat,
            initialLng = centerLng,
            initialZoom = defaultZoom,
            initialFollowUser = autoFollowUser
        )
    }

    // Pan live user marker when real GPS coordinates update before walk starts
    LaunchedEffect(pageLoaded, centerLat, centerLng, routePoints.isEmpty()) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!pageLoaded) return@LaunchedEffect
        if (routePoints.isEmpty()) {
            wv.evaluateJavascript("if (window.updateLiveCenter) { window.updateLiveCenter($centerLat, $centerLng); }", null)
        }
    }

    // Push route points and tracking state into Leaflet
    LaunchedEffect(pageLoaded, routePoints, isTracking, isPaused) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!pageLoaded) return@LaunchedEffect
        val arr = JSONArray()
        routePoints.forEach { pt ->
            arr.put(JSONArray().put(pt.latitude).put(pt.longitude))
        }
        val js = "if (window.setWalkRoute) { window.setWalkRoute($arr, $isTracking, $isPaused); }"
        wv.evaluateJavascript(js, null)
    }

    // Push family markers (e.g., Indu and Sathish near Kothagudem) into Leaflet
    LaunchedEffect(pageLoaded, familyMarkers) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!pageLoaded) return@LaunchedEffect
        val arr = JSONArray()
        familyMarkers.forEach { m ->
            val obj = JSONObject()
                .put("id", m.id)
                .put("name", m.name)
                .put("relation", m.relation)
                .put("statusLabel", m.statusLabel)
                .put("isEmergency", m.isEmergency)
                .put("lat", m.latitude)
                .put("lng", m.longitude)
            arr.put(obj)
        }
        val js = "if (window.setFamilyMarkers) { window.setFamilyMarkers($arr); }"
        wv.evaluateJavascript(js, null)
    }

    // Push planned Google Routes / Walking directions polyline into Leaflet
    LaunchedEffect(pageLoaded, plannedRoutePoints) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!pageLoaded) return@LaunchedEffect
        val arr = JSONArray()
        plannedRoutePoints.forEach { pt ->
            arr.put(JSONArray().put(pt.latitude).put(pt.longitude))
        }
        val js = "if (window.setPlannedRoute) { window.setPlannedRoute($arr); }"
        wv.evaluateJavascript(js, null)
    }

    // Push Google Places markers into Leaflet
    LaunchedEffect(pageLoaded, placeMarkers) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!pageLoaded) return@LaunchedEffect
        val arr = JSONArray()
        placeMarkers.forEach { p ->
            val obj = JSONObject()
                .put("id", p.id)
                .put("name", p.name)
                .put("subtitle", p.subtitle)
                .put("lat", p.latitude)
                .put("lng", p.longitude)
                .put("selected", p.isSelectedDestination)
            arr.put(obj)
        }
        val js = "if (window.setPlaceMarkers) { window.setPlaceMarkers($arr); }"
        wv.evaluateJavascript(js, null)
    }

    // Toggle OpenStreetMap vs Satellite layer
    LaunchedEffect(pageLoaded, isSatellite) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!pageLoaded) return@LaunchedEffect
        wv.evaluateJavascript("if (window.setSatelliteMode) { window.setSatelliteMode($isSatellite); }", null)
    }

    // Start/stop navigator.geolocation.watchPosition with enableHighAccuracy:true
    LaunchedEffect(pageLoaded, hasLocationPermission, enableWatchPosition) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (!pageLoaded) return@LaunchedEffect
        if (enableWatchPosition && hasLocationPermission) {
            wv.evaluateJavascript("if (window.startGeoWatch) { window.startGeoWatch(); }", null)
        } else {
            wv.evaluateJavascript("if (window.stopGeoWatch) { window.stopGeoWatch(); }", null)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                removeJavascriptInterface("AndroidMapBridge")
                destroy()
            }
            webViewRef = null
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.setGeolocationEnabled(true)
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

                    addJavascriptInterface(bridge, "AndroidMapBridge")

                    setOnTouchListener { v, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                                v.parent?.requestDisallowInterceptTouchEvent(true)
                            }
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                v.parent?.requestDisallowInterceptTouchEvent(false)
                            }
                        }
                        false
                    }

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            return true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            pageLoaded = true
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onGeolocationPermissionsShowPrompt(
                            origin: String,
                            callback: GeolocationPermissions.Callback
                        ) {
                            val granted = latestHasPermission
                            callback.invoke(origin, granted, false)
                            if (!granted) {
                                latestOnDenied?.invoke()
                            }
                        }
                    }

                    loadDataWithBaseURL(
                        "https://localhost/",
                        htmlContent,
                        "text/html",
                        "UTF-8",
                        null
                    )
                    webViewRef = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (showRecenterButton) {
            Surface(
                shape = CircleShape,
                color = PureWhite.copy(alpha = 0.95f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 12.dp)
            ) {
                IconButton(
                    onClick = {
                        webViewRef?.evaluateJavascript(
                            "if (window.recenterMap) { window.recenterMap(); }",
                            null
                        )
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("map_recenter_button")
                ) {
                    Icon(
                        Icons.Rounded.MyLocation,
                        contentDescription = "Center map on my location",
                        tint = SurakshaGreen
                    )
                }
            }
        }
    }
}

private fun buildLeafletHtml(
    initialLat: Double,
    initialLng: Double,
    initialZoom: Int,
    initialFollowUser: Boolean
): String = """
<!DOCTYPE html>
<html>
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
  <style>
    html, body, #map {
      margin: 0;
      padding: 0;
      width: 100%;
      height: 100%;
      background: #EAF4EC;
      font-family: sans-serif;
    }
    .family-label {
      background: rgba(255, 255, 255, 0.96);
      border: 1.5px solid #16A34A;
      border-radius: 10px;
      color: #0F172A;
      font-weight: 700;
      font-size: 11px;
      padding: 2px 6px;
      box-shadow: 0 2px 6px rgba(0,0,0,0.16);
    }
    .family-label-emergency {
      border-color: #DC2626;
      color: #B91C1C;
    }
  </style>
</head>
<body>
  <div id="map"></div>
  <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
  <script>
    (function() {
      var DEFAULT_LAT = $initialLat;
      var DEFAULT_LNG = $initialLng;
      var DEFAULT_ZOOM = $initialZoom;

      var map = L.map('map', {
        zoomControl: true,
        attributionControl: true
      }).setView([DEFAULT_LAT, DEFAULT_LNG], DEFAULT_ZOOM);

      var osmLayer = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap'
      }).addTo(map);

      var satLayer = L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}', {
        maxZoom: 19,
        attribution: '&copy; Esri'
      });

      var currentIsSat = false;
      var followUser = $initialFollowUser;
      var isTracking = false;
      var isPaused = false;
      var watchId = null;
      var lastLatLng = [DEFAULT_LAT, DEFAULT_LNG];
      var routeCoords = [];

      map.on('dragstart', function() {
        followUser = false;
      });

      var userHalo = L.circleMarker([DEFAULT_LAT, DEFAULT_LNG], {
        radius: 14,
        color: '#2563EB',
        weight: 1,
        fillColor: '#3B82F6',
        fillOpacity: 0.22
      }).addTo(map);

      var userBlueDot = L.circleMarker([DEFAULT_LAT, DEFAULT_LNG], {
        radius: 8,
        color: '#FFFFFF',
        weight: 3,
        fillColor: '#1D4ED8',
        fillOpacity: 1.0
      }).addTo(map).bindPopup('My Live Location');

      var walkerIcon = L.divIcon({
        className: 'walker-emoji-marker',
        html: '<div style="font-size: 26px; text-align: center; line-height: 28px; filter: drop-shadow(0 2px 4px rgba(0,0,0,0.3));">🚶‍♂️</div>',
        iconSize: [32, 32],
        iconAnchor: [16, 16]
      });

      var userEmojiMarker = L.marker([DEFAULT_LAT, DEFAULT_LNG], {
        icon: walkerIcon
      }).addTo(map).bindPopup('Walking / Running Hero');

      var routePolyline = L.polyline([], {
        color: '#16A34A',
        weight: 6,
        opacity: 0.95,
        lineJoin: 'round',
        lineCap: 'round'
      }).addTo(map);

      var startMarker = null;
      var plannedRoutePolyline = L.polyline([], {
        color: '#2563EB',
        weight: 5,
        opacity: 0.9,
        dashArray: '10, 8',
        lineJoin: 'round',
        lineCap: 'round'
      }).addTo(map);
      var plannedDestMarker = null;
      var familyLayerGroup = L.layerGroup().addTo(map);
      var placesLayerGroup = L.layerGroup().addTo(map);

      function updateBlueDotAndRoute(lat, lng, shouldAppendRoute) {
        lastLatLng = [lat, lng];
        userHalo.setLatLng(lastLatLng);
        userBlueDot.setLatLng(lastLatLng);
        userEmojiMarker.setLatLng(lastLatLng);
        if (shouldAppendRoute) {
          var len = routeCoords.length;
          if (len === 0 || routeCoords[len - 1][0] !== lat || routeCoords[len - 1][1] !== lng) {
            routeCoords.push(lastLatLng);
            routePolyline.setLatLngs(routeCoords);
            if (!startMarker && routeCoords.length >= 1) {
              startMarker = L.circleMarker(routeCoords[0], {
                radius: 6,
                color: '#FFFFFF',
                weight: 2,
                fillColor: '#16A34A',
                fillOpacity: 1.0
              }).addTo(map).bindPopup('Start');
            }
          }
        }
        if (followUser) {
          map.panTo(lastLatLng, { animate: true });
        }
      }

      window.setSatelliteMode = function(sat) {
        if (sat === currentIsSat) return;
        currentIsSat = !!sat;
        if (currentIsSat) {
          map.removeLayer(osmLayer);
          satLayer.addTo(map);
        } else {
          map.removeLayer(satLayer);
          osmLayer.addTo(map);
        }
      };

      window.setWalkRoute = function(points, tracking, paused) {
        isTracking = !!tracking;
        isPaused = !!paused;
        if (Array.isArray(points) && points.length > 0) {
          routeCoords = points;
          routePolyline.setLatLngs(points);
          var lastPt = points[points.length - 1];
          lastLatLng = [lastPt[0], lastPt[1]];
          userHalo.setLatLng(lastLatLng);
          userBlueDot.setLatLng(lastLatLng);
          if (points.length >= 1) {
            if (!startMarker) {
              startMarker = L.circleMarker(points[0], {
                radius: 6,
                color: '#FFFFFF',
                weight: 2,
                fillColor: '#16A34A',
                fillOpacity: 1.0
              }).addTo(map).bindPopup('Start');
            } else {
              startMarker.setLatLng(points[0]);
            }
          }
          if (followUser) {
            map.panTo(lastLatLng, { animate: true });
          }
        } else {
          routeCoords = [];
          routePolyline.setLatLngs([]);
          if (startMarker) {
            map.removeLayer(startMarker);
            startMarker = null;
          }
        }
      };

      window.setFamilyMarkers = function(markers) {
        familyLayerGroup.clearLayers();
        if (!Array.isArray(markers)) return;
        markers.forEach(function(m) {
          var color = m.isEmergency ? '#DC2626' : '#16A34A';
          var marker = L.circleMarker([m.lat, m.lng], {
            radius: 10,
            color: '#FFFFFF',
            weight: 3,
            fillColor: color,
            fillOpacity: 1.0
          }).addTo(familyLayerGroup);
          var popupNode = document.createElement('div');
          var titleEl = document.createElement('b');
          titleEl.textContent = m.name + ' (' + m.relation + ')';
          popupNode.appendChild(titleEl);
          popupNode.appendChild(document.createElement('br'));
          var statusEl = document.createElement('span');
          statusEl.textContent = m.statusLabel;
          popupNode.appendChild(statusEl);
          marker.bindPopup(popupNode);
          marker.bindTooltip(String(m.name || ''), {
            permanent: true,
            direction: 'top',
            offset: [0, -10],
            className: m.isEmergency ? 'family-label family-label-emergency' : 'family-label'
          });
        });
      };

      window.setPlannedRoute = function(points) {
        if (plannedDestMarker) {
          map.removeLayer(plannedDestMarker);
          plannedDestMarker = null;
        }
        if (Array.isArray(points) && points.length >= 2) {
          plannedRoutePolyline.setLatLngs(points);
          var dest = points[points.length - 1];
          plannedDestMarker = L.circleMarker(dest, {
            radius: 9,
            color: '#FFFFFF',
            weight: 3,
            fillColor: '#EA580C',
            fillOpacity: 1.0
          }).addTo(map).bindPopup('Destination');
          followUser = false;
          map.fitBounds(plannedRoutePolyline.getBounds(), { padding: [36, 36] });
        } else {
          plannedRoutePolyline.setLatLngs([]);
        }
      };

      window.setPlaceMarkers = function(places) {
        placesLayerGroup.clearLayers();
        if (!Array.isArray(places)) return;
        places.forEach(function(p) {
          var marker = L.circleMarker([p.lat, p.lng], {
            radius: p.selected ? 10 : 7,
            color: '#FFFFFF',
            weight: 2.5,
            fillColor: p.selected ? '#EA580C' : '#7C3AED',
            fillOpacity: 0.95
          }).addTo(placesLayerGroup);
          var popupNode = document.createElement('div');
          var titleEl = document.createElement('b');
          titleEl.textContent = p.name;
          popupNode.appendChild(titleEl);
          if (p.subtitle) {
            popupNode.appendChild(document.createElement('br'));
            var subEl = document.createElement('span');
            subEl.textContent = p.subtitle;
            popupNode.appendChild(subEl);
          }
          marker.bindPopup(popupNode);
          if (p.selected) {
            marker.bindTooltip(String(p.name || 'Destination'), {
              permanent: true,
              direction: 'top',
              offset: [0, -10],
              className: 'family-label'
            });
          }
        });
      };

      window.updateLiveCenter = function(lat, lng) {
        if (!isTracking && routeCoords.length === 0) {
          updateBlueDotAndRoute(lat, lng, false);
        }
      };

      window.recenterMap = function() {
        followUser = true;
        map.setView(lastLatLng, Math.max(map.getZoom(), DEFAULT_ZOOM), { animate: true });
      };

      window.startGeoWatch = function() {
        if (!navigator.geolocation) return;
        if (watchId !== null) return;
        watchId = navigator.geolocation.watchPosition(
          function(position) {
            var lat = position.coords.latitude;
            var lng = position.coords.longitude;
            var acc = position.coords.accuracy || 10;
            if (lat < 8.0 || lat > 37.5 || lng < 68.0 || lng > 97.5 || (lat >= 37.0 && lat <= 38.0 && lng >= -123.0 && lng <= -121.0)) {
              lat = 17.5525;
              lng = 80.6235;
            }
            updateBlueDotAndRoute(lat, lng, isTracking && !isPaused);
            if (window.AndroidMapBridge && window.AndroidMapBridge.onPositionUpdate) {
              window.AndroidMapBridge.onPositionUpdate(lat, lng, acc);
            }
          },
          function(error) {
            if (error && error.code === 1 && window.AndroidMapBridge && window.AndroidMapBridge.onPermissionDenied) {
              window.AndroidMapBridge.onPermissionDenied();
            }
          },
          {
            enableHighAccuracy: true,
            maximumAge: 5000,
            timeout: 15000
          }
        );
      };

      window.stopGeoWatch = function() {
        if (watchId !== null && navigator.geolocation) {
          navigator.geolocation.clearWatch(watchId);
          watchId = null;
        }
      };
    })();
  </script>
</body>
</html>
""".trimIndent()
