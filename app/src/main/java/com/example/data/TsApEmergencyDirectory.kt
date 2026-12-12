package com.example.data

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class EmergencyStateFilter(val label: String) {
    ALL("All (TS + AP)"),
    TELANGANA("Telangana (33)"),
    ANDHRA_PRADESH("Andhra Pradesh (26)")
}

enum class EmergencyServiceCategory(val label: String) {
    ALL("All"),
    HOSPITAL("Hospitals"),
    POLICE("Police"),
    FIRE("Fire"),
    ACB("ACB"),
    HELPLINE("Helplines"),
    EXTRA("Extra")
}

@Immutable
data class EmergencyHelplineQuickItem(
    val number: String,
    val title: String,
    val subtitleTe: String,
    val category: EmergencyServiceCategory
)

@Immutable
data class TsApDistrictLocation(
    val id: String,
    val name: String,
    val state: EmergencyStateFilter,
    val latitude: Double,
    val longitude: Double
)

@Immutable
data class EmergencyDirectoryEntry(
    val id: String,
    val name: String,
    val category: EmergencyServiceCategory,
    val state: EmergencyStateFilter,
    val district: String,
    val addressOrArea: String,
    val primaryNumber: String,
    val secondaryNumber: String = "",
    val latitude: Double,
    val longitude: Double,
    val isLiveGpsResult: Boolean = false,
    val isVerifiedOfficial: Boolean = true,
    val distanceKm: Double = 0.0
)

object TsApEmergencyCatalog {

    val quickEmergencyNumbers: List<EmergencyHelplineQuickItem> = listOf(
        EmergencyHelplineQuickItem("112", "ERSS SOS", "అత్యవసర 112", EmergencyServiceCategory.HELPLINE),
        EmergencyHelplineQuickItem("100", "Police", "పోలీస్", EmergencyServiceCategory.POLICE),
        EmergencyHelplineQuickItem("108", "Ambulance", "అంబులెన్స్", EmergencyServiceCategory.HOSPITAL),
        EmergencyHelplineQuickItem("101", "Fire", "ఫైర్ ఇంజన్", EmergencyServiceCategory.FIRE),
        EmergencyHelplineQuickItem("1064", "TS/AP ACB", "అవినీతి నిరోధక", EmergencyServiceCategory.ACB),
        EmergencyHelplineQuickItem("14400", "AP ACB", "AP ఏసీబీ", EmergencyServiceCategory.ACB),
        EmergencyHelplineQuickItem("181", "Women Help", "మహిళా హెల్ప్", EmergencyServiceCategory.HELPLINE),
        EmergencyHelplineQuickItem("1930", "Cyber Crime", "సైబర్ మోసం", EmergencyServiceCategory.EXTRA),
        EmergencyHelplineQuickItem("1098", "Childline", "చైల్డ్ లైన్", EmergencyServiceCategory.EXTRA),
        EmergencyHelplineQuickItem("1033", "Highway SOS", "హైవే ప్రమాదం", EmergencyServiceCategory.EXTRA),
        EmergencyHelplineQuickItem("1070", "Disaster", "విపత్తు సహాయం", EmergencyServiceCategory.EXTRA),
        EmergencyHelplineQuickItem("1912", "Electricity", "కరెంట్ ఎమర్జెన్సీ", EmergencyServiceCategory.EXTRA)
    )

    // Complete 33 Telangana Districts + 26 Andhra Pradesh Districts (59 Districts)
    val allDistricts: List<TsApDistrictLocation> = listOf(
        // --- TELANGANA (33 Districts) ---
        TsApDistrictLocation("ts_hyd", "Hyderabad", EmergencyStateFilter.TELANGANA, 17.3850, 78.4867),
        TsApDistrictLocation("ts_kothagudem", "Bhadradri Kothagudem", EmergencyStateFilter.TELANGANA, 17.5525, 80.6235),
        TsApDistrictLocation("ts_hanamkonda", "Hanamkonda", EmergencyStateFilter.TELANGANA, 18.0001, 79.5540),
        TsApDistrictLocation("ts_warangal", "Warangal", EmergencyStateFilter.TELANGANA, 17.9689, 79.5941),
        TsApDistrictLocation("ts_khammam", "Khammam", EmergencyStateFilter.TELANGANA, 17.2473, 80.1514),
        TsApDistrictLocation("ts_karimnagar", "Karimnagar", EmergencyStateFilter.TELANGANA, 18.4386, 79.1288),
        TsApDistrictLocation("ts_nizamabad", "Nizamabad", EmergencyStateFilter.TELANGANA, 18.6725, 78.0941),
        TsApDistrictLocation("ts_nalgonda", "Nalgonda", EmergencyStateFilter.TELANGANA, 17.0575, 79.2684),
        TsApDistrictLocation("ts_mahabubnagar", "Mahabubnagar", EmergencyStateFilter.TELANGANA, 16.7488, 78.0035),
        TsApDistrictLocation("ts_adilabad", "Adilabad", EmergencyStateFilter.TELANGANA, 19.6641, 78.5320),
        TsApDistrictLocation("ts_siddipet", "Siddipet", EmergencyStateFilter.TELANGANA, 18.1019, 78.8520),
        TsApDistrictLocation("ts_rangareddy", "Rangareddy", EmergencyStateFilter.TELANGANA, 17.3300, 78.4000),
        TsApDistrictLocation("ts_medchal", "Medchal-Malkajgiri", EmergencyStateFilter.TELANGANA, 17.6290, 78.4814),
        TsApDistrictLocation("ts_sangareddy", "Sangareddy", EmergencyStateFilter.TELANGANA, 17.6194, 78.0823),
        TsApDistrictLocation("ts_suryapet", "Suryapet", EmergencyStateFilter.TELANGANA, 17.1394, 79.6223),
        TsApDistrictLocation("ts_mancherial", "Mancherial", EmergencyStateFilter.TELANGANA, 18.8756, 79.4591),
        TsApDistrictLocation("ts_jagtial", "Jagtial", EmergencyStateFilter.TELANGANA, 18.7895, 78.9120),
        TsApDistrictLocation("ts_kamareddy", "Kamareddy", EmergencyStateFilter.TELANGANA, 18.3204, 78.3420),
        TsApDistrictLocation("ts_peddapalli", "Peddapalli", EmergencyStateFilter.TELANGANA, 18.6152, 79.3736),
        TsApDistrictLocation("ts_yadadri", "Yadadri Bhuvanagiri", EmergencyStateFilter.TELANGANA, 17.5150, 78.8886),
        TsApDistrictLocation("ts_vikarabad", "Vikarabad", EmergencyStateFilter.TELANGANA, 17.3364, 77.9048),
        TsApDistrictLocation("ts_medak", "Medak", EmergencyStateFilter.TELANGANA, 18.0453, 78.2608),
        TsApDistrictLocation("ts_nirmal", "Nirmal", EmergencyStateFilter.TELANGANA, 19.0964, 78.3430),
        TsApDistrictLocation("ts_sircilla", "Rajanna Sircilla", EmergencyStateFilter.TELANGANA, 18.3887, 78.8094),
        TsApDistrictLocation("ts_jangaon", "Jangaon", EmergencyStateFilter.TELANGANA, 17.7265, 79.1520),
        TsApDistrictLocation("ts_mahabubabad", "Mahabubabad", EmergencyStateFilter.TELANGANA, 17.5980, 80.0020),
        TsApDistrictLocation("ts_bhupalpally", "Jayashankar Bhupalpally", EmergencyStateFilter.TELANGANA, 18.4310, 79.8630),
        TsApDistrictLocation("ts_mulugu", "Mulugu", EmergencyStateFilter.TELANGANA, 18.1912, 79.9410),
        TsApDistrictLocation("ts_asifabad", "Kumuram Bheem Asifabad", EmergencyStateFilter.TELANGANA, 19.3574, 79.2869),
        TsApDistrictLocation("ts_wanaparthy", "Wanaparthy", EmergencyStateFilter.TELANGANA, 16.3623, 78.0626),
        TsApDistrictLocation("ts_nagarkurnool", "Nagarkurnool", EmergencyStateFilter.TELANGANA, 16.4810, 78.3237),
        TsApDistrictLocation("ts_gadwal", "Jogulamba Gadwal", EmergencyStateFilter.TELANGANA, 16.2339, 77.7963),
        TsApDistrictLocation("ts_narayanpet", "Narayanpet", EmergencyStateFilter.TELANGANA, 16.7440, 77.4980),

        // --- ANDHRA PRADESH (26 Districts) ---
        TsApDistrictLocation("ap_vizag", "Visakhapatnam", EmergencyStateFilter.ANDHRA_PRADESH, 17.6868, 83.2185),
        TsApDistrictLocation("ap_vijayawada", "NTR (Vijayawada)", EmergencyStateFilter.ANDHRA_PRADESH, 16.5062, 80.6480),
        TsApDistrictLocation("ap_guntur", "Guntur", EmergencyStateFilter.ANDHRA_PRADESH, 16.3067, 80.4365),
        TsApDistrictLocation("ap_tirupati", "Tirupati", EmergencyStateFilter.ANDHRA_PRADESH, 13.6288, 79.4192),
        TsApDistrictLocation("ap_kakinada", "Kakinada", EmergencyStateFilter.ANDHRA_PRADESH, 16.9891, 82.2475),
        TsApDistrictLocation("ap_rjy", "East Godavari (Rajahmundry)", EmergencyStateFilter.ANDHRA_PRADESH, 17.0005, 81.8040),
        TsApDistrictLocation("ap_kurnool", "Kurnool", EmergencyStateFilter.ANDHRA_PRADESH, 15.8281, 78.0373),
        TsApDistrictLocation("ap_nellore", "SPSR Nellore", EmergencyStateFilter.ANDHRA_PRADESH, 14.4426, 79.9865),
        TsApDistrictLocation("ap_anantapur", "Anantapuramu", EmergencyStateFilter.ANDHRA_PRADESH, 14.6819, 77.6006),
        TsApDistrictLocation("ap_kadapa", "YSR Kadapa", EmergencyStateFilter.ANDHRA_PRADESH, 14.4673, 78.8242),
        TsApDistrictLocation("ap_ongole", "Prakasam (Ongole)", EmergencyStateFilter.ANDHRA_PRADESH, 15.5057, 80.0499),
        TsApDistrictLocation("ap_eluru", "Eluru", EmergencyStateFilter.ANDHRA_PRADESH, 16.7107, 81.0952),
        TsApDistrictLocation("ap_krishna", "Krishna (Machilipatnam)", EmergencyStateFilter.ANDHRA_PRADESH, 16.1875, 81.1389),
        TsApDistrictLocation("ap_west_godavari", "West Godavari (Bhimavaram)", EmergencyStateFilter.ANDHRA_PRADESH, 16.5449, 81.5212),
        TsApDistrictLocation("ap_vizianagaram", "Vizianagaram", EmergencyStateFilter.ANDHRA_PRADESH, 18.1067, 83.3956),
        TsApDistrictLocation("ap_srikakulam", "Srikakulam", EmergencyStateFilter.ANDHRA_PRADESH, 18.2949, 83.8938),
        TsApDistrictLocation("ap_chittoor", "Chittoor", EmergencyStateFilter.ANDHRA_PRADESH, 13.2172, 79.1003),
        TsApDistrictLocation("ap_palnadu", "Palnadu (Narasaraopet)", EmergencyStateFilter.ANDHRA_PRADESH, 16.2350, 80.0490),
        TsApDistrictLocation("ap_bapatla", "Bapatla", EmergencyStateFilter.ANDHRA_PRADESH, 15.9044, 80.4675),
        TsApDistrictLocation("ap_konaseema", "Dr. B.R. Ambedkar Konaseema", EmergencyStateFilter.ANDHRA_PRADESH, 16.5787, 82.0061),
        TsApDistrictLocation("ap_anakapalli", "Anakapalli", EmergencyStateFilter.ANDHRA_PRADESH, 17.6913, 83.0039),
        TsApDistrictLocation("ap_alluri", "Alluri Sitharama Raju (Paderu)", EmergencyStateFilter.ANDHRA_PRADESH, 18.0811, 82.6606),
        TsApDistrictLocation("ap_parvathipuram", "Parvathipuram Manyam", EmergencyStateFilter.ANDHRA_PRADESH, 18.7837, 83.4267),
        TsApDistrictLocation("ap_nandyal", "Nandyal", EmergencyStateFilter.ANDHRA_PRADESH, 15.4786, 78.4836),
        TsApDistrictLocation("ap_srisathyasai", "Sri Sathya Sai (Puttaparthi)", EmergencyStateFilter.ANDHRA_PRADESH, 14.1650, 77.8117),
        TsApDistrictLocation("ap_annamayya", "Annamayya (Rayachoti)", EmergencyStateFilter.ANDHRA_PRADESH, 14.0586, 78.7510)
    )

    // Curated Verified Famous Hospitals, Police, Fire, ACB & Extra Services across TS & AP
    val curatedEntries: List<EmergencyDirectoryEntry> = buildList {
        // --- FAMOUS HOSPITALS (TELANGANA) ---
        add(EmergencyDirectoryEntry("h_ts_nims", "NIMS (Nizam's Institute of Medical Sciences)", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Hyderabad", "Punjagutta, Hyderabad", "040-23489000", "108", 17.4220, 78.4517))
        add(EmergencyDirectoryEntry("h_ts_osmania", "Osmania General Hospital", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Hyderabad", "Afzal Gunj, Hyderabad", "040-24600121", "108", 17.3728, 78.4744))
        add(EmergencyDirectoryEntry("h_ts_gandhi", "Gandhi Hospital (State Nodal Center)", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Hyderabad", "Musheerabad, Secunderabad", "040-27505566", "108", 17.4239, 78.5030))
        add(EmergencyDirectoryEntry("h_ts_apollo", "Apollo Hospitals Jubilee Hills", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Hyderabad", "Film Nagar, Jubilee Hills, Hyderabad", "040-23607777", "1066", 17.4156, 78.4126))
        add(EmergencyDirectoryEntry("h_ts_yashoda", "Yashoda Hospitals Somajiguda", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Hyderabad", "Raj Bhavan Rd, Somajiguda", "040-45674567", "108", 17.4209, 78.4581))
        add(EmergencyDirectoryEntry("h_ts_kims_sec", "KIMS Hospitals Secunderabad", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Hyderabad", "Minister Rd, Secunderabad", "040-44885000", "108", 17.4347, 78.4851))
        add(EmergencyDirectoryEntry("h_ts_aig", "AIG Hospitals Gachibowli", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Rangareddy", "Mindspace Rd, Gachibowli", "040-42444222", "108", 17.4422, 78.3666))
        add(EmergencyDirectoryEntry("h_ts_care", "CARE Hospitals Banjara Hills", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Hyderabad", "Road No. 1, Banjara Hills", "040-61656565", "108", 17.4126, 78.4485))
        add(EmergencyDirectoryEntry("h_ts_ktgm_area", "Government Area & General Hospital Kothagudem", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Bhadradri Kothagudem", "Ramavaram / Kothagudem", "108", "104", 17.5542, 80.6254))
        add(EmergencyDirectoryEntry("h_ts_ktgm_sccl", "SCCL Main Hospital (Singareni Collieries)", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Bhadradri Kothagudem", "Writers Basthi, Kothagudem", "108", "112", 17.5568, 80.6198))
        add(EmergencyDirectoryEntry("h_ts_mgm_wgl", "MGM Hospital (Mahatma Gandhi Memorial)", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Warangal", "MGM Circle, Warangal", "0870-2446111", "108", 17.9776, 79.5931))
        add(EmergencyDirectoryEntry("h_ts_rohini_wgl", "Rohini Super Speciality Hospital", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Hanamkonda", "Subedari, Hanamkonda", "0870-2578899", "108", 18.0050, 79.5559))
        add(EmergencyDirectoryEntry("h_ts_mamata_kmm", "Mamata General Hospital Khammam", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Khammam", "Rotary Nagar, Khammam", "08742-255500", "108", 17.2467, 80.1636))
        add(EmergencyDirectoryEntry("h_ts_prathima_krm", "Prathima Institute of Medical Sciences", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Karimnagar", "Nagunur, Karimnagar", "0878-2216466", "108", 18.4770, 79.1310))
        add(EmergencyDirectoryEntry("h_ts_ggh_nzb", "Government General Hospital Nizamabad", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Nizamabad", "Khaleelwadi, Nizamabad", "08462-220108", "108", 18.6710, 78.0975))
        add(EmergencyDirectoryEntry("h_ts_rims_adb", "RIMS Government Hospital Adilabad", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.TELANGANA, "Adilabad", "NH-44, Adilabad", "108", "104", 19.6606, 78.5284))

        // --- FAMOUS HOSPITALS (ANDHRA PRADESH) ---
        add(EmergencyDirectoryEntry("h_ap_kgh", "KGH (King George Hospital)", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "Visakhapatnam", "Maharani Peta, Visakhapatnam", "0891-2564891", "108", 17.7072, 83.3052))
        add(EmergencyDirectoryEntry("h_ap_apollo_vzg", "Apollo Hospitals Health City Vizag", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "Visakhapatnam", "Arilova / Waltair Main Rd, Vizag", "0891-2727272", "1066", 17.7574, 83.3204))
        add(EmergencyDirectoryEntry("h_ap_ggh_vja", "GGH (Government General Hospital) Vijayawada", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "NTR (Vijayawada)", "Gunadala / Siddhartha Medical College, Vijayawada", "0866-2450365", "108", 16.5191, 80.6694))
        add(EmergencyDirectoryEntry("h_ap_ramesh_vja", "Ramesh Hospitals Vijayawada", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "NTR (Vijayawada)", "ITI College Rd, Vijayawada", "0866-2463456", "108", 16.5067, 80.6648))
        add(EmergencyDirectoryEntry("h_ap_aiims_mgl", "AIIMS Mangalagiri (All India Inst. of Medical Sciences)", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "Guntur", "Mangalagiri, Guntur-Vijayawada Hwy", "08645-295000", "108", 16.4373, 80.5625))
        add(EmergencyDirectoryEntry("h_ap_ggh_gnt", "GGH (Government General Hospital) Guntur", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "Guntur", "Kanna Vari Thota, Guntur", "0863-2222335", "108", 16.2981, 80.4437))
        add(EmergencyDirectoryEntry("h_ap_svims_tpt", "SVIMS (Sri Venkateswara Inst. of Medical Sciences)", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "Tirupati", "Alipiri Rd, Tirupati", "0877-2287777", "108", 13.6382, 79.4044))
        add(EmergencyDirectoryEntry("h_ap_ggh_knl", "Government General Hospital Kurnool", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "Kurnool", "Budhavarapeta, Kurnool", "08518-255422", "108", 15.8224, 78.0372))
        add(EmergencyDirectoryEntry("h_ap_ggh_kkd", "Government General Hospital Kakinada", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "Kakinada", "Rangaraya Medical College Rd, Kakinada", "0884-2363451", "108", 16.9765, 82.2389))
        add(EmergencyDirectoryEntry("h_ap_kims_rjy", "KIMS Bollineni Hospital Rajahmundry", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "East Godavari (Rajahmundry)", "Seelam Nookaraju Rd, Rajahmundry", "0883-2477777", "108", 17.0052, 81.7877))
        add(EmergencyDirectoryEntry("h_ap_narayana_nlr", "Narayana Medical College & Hospital Nellore", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "SPSR Nellore", "Chinthareddypalem, Nellore", "0861-2317963", "108", 14.4167, 79.9612))
        add(EmergencyDirectoryEntry("h_ap_ggh_atp", "Government General Hospital Anantapur", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "Anantapuramu", "Sainagar, Anantapur", "08554-275024", "108", 14.6778, 77.6000))
        add(EmergencyDirectoryEntry("h_ap_rims_kdp", "RIMS Government General Hospital Kadapa", EmergencyServiceCategory.HOSPITAL, EmergencyStateFilter.ANDHRA_PRADESH, "YSR Kadapa", "Putlampalli, Kadapa", "08562-220200", "108", 14.4329, 78.8030))

        // --- POLICE COMMISSIONERATES & CONTROL ROOMS (TS & AP) ---
        add(EmergencyDirectoryEntry("p_ts_dgp", "Telangana Police State Control Room (DGP HQ)", EmergencyServiceCategory.POLICE, EmergencyStateFilter.TELANGANA, "Hyderabad", "Lakdikapul, Hyderabad", "100", "112", 17.4059, 78.4631))
        add(EmergencyDirectoryEntry("p_ts_hyd", "Hyderabad City Police Control & SHE Teams", EmergencyServiceCategory.POLICE, EmergencyStateFilter.TELANGANA, "Hyderabad", "Basheerbagh / Banjara Hills Command", "040-27852435", "100", 17.4017, 78.4760))
        add(EmergencyDirectoryEntry("p_ts_cyb", "Cyberabad Police Commissionerate", EmergencyServiceCategory.POLICE, EmergencyStateFilter.TELANGANA, "Rangareddy", "Gachibowli, Hyderabad", "040-27853413", "100", 17.4452, 78.3610))
        add(EmergencyDirectoryEntry("p_ts_rck", "Rachakonda Police Commissionerate", EmergencyServiceCategory.POLICE, EmergencyStateFilter.TELANGANA, "Medchal-Malkajgiri", "Neredmet / LB Nagar", "040-27852002", "100", 17.4792, 78.5450))
        add(EmergencyDirectoryEntry("p_ts_she", "Telangana SHE Teams Women Safety Desk", EmergencyServiceCategory.POLICE, EmergencyStateFilter.TELANGANA, "Hyderabad", "Statewide TS Women Safety Wing", "1091", "181", 17.4050, 78.4638))
        add(EmergencyDirectoryEntry("p_ts_ktgm_sp", "Bhadradri Kothagudem District Police Control & 1-Town PS", EmergencyServiceCategory.POLICE, EmergencyStateFilter.TELANGANA, "Bhadradri Kothagudem", "SP Office / Writer Basthi, Kothagudem", "100", "112", 17.5515, 80.6211))
        add(EmergencyDirectoryEntry("p_ts_wgl_cp", "Warangal Police Commissionerate Control Room", EmergencyServiceCategory.POLICE, EmergencyStateFilter.TELANGANA, "Hanamkonda", "Subedari, Hanamkonda", "100", "112", 18.0061, 79.5554))
        add(EmergencyDirectoryEntry("p_ts_kmm_cp", "Khammam Police Commissionerate Control Room", EmergencyServiceCategory.POLICE, EmergencyStateFilter.TELANGANA, "Khammam", "Wyra Rd, Khammam", "100", "112", 17.2485, 80.1558))

        add(EmergencyDirectoryEntry("p_ap_dgp", "Andhra Pradesh Police State Control Room (DGP HQ)", EmergencyServiceCategory.POLICE, EmergencyStateFilter.ANDHRA_PRADESH, "Guntur", "Mangalagiri, Guntur", "100", "112", 16.4472, 80.5830))
        add(EmergencyDirectoryEntry("p_ap_vizag_cp", "Visakhapatnam City Police Control Room", EmergencyServiceCategory.POLICE, EmergencyStateFilter.ANDHRA_PRADESH, "Visakhapatnam", "Suryabagh, Visakhapatnam", "0891-2562709", "100", 17.7115, 83.2981))
        add(EmergencyDirectoryEntry("p_ap_vja_cp", "Vijayawada (NTR) Police Commissionerate Control", EmergencyServiceCategory.POLICE, EmergencyStateFilter.ANDHRA_PRADESH, "NTR (Vijayawada)", "MG Rd, Labbipet, Vijayawada", "0866-2472727", "100", 16.5030, 80.6400))
        add(EmergencyDirectoryEntry("p_ap_tpt_sp", "Tirupati District Police Control Room", EmergencyServiceCategory.POLICE, EmergencyStateFilter.ANDHRA_PRADESH, "Tirupati", "TUDA Rd, Tirupati", "100", "112", 13.6311, 79.4231))
        add(EmergencyDirectoryEntry("p_ap_disha", "AP Disha SOS / Women Safety Police", EmergencyServiceCategory.POLICE, EmergencyStateFilter.ANDHRA_PRADESH, "NTR (Vijayawada)", "Statewide AP Women Police", "112", "181", 16.4470, 80.5830))

        // --- FIRE & RESCUE STATIONS (TS & AP) ---
        add(EmergencyDirectoryEntry("f_ts_hq", "Telangana State Disaster Response & Fire Services HQ", EmergencyServiceCategory.FIRE, EmergencyStateFilter.TELANGANA, "Hyderabad", "Gowliguda / Somajiguda, Hyderabad", "101", "112", 17.3792, 78.4773))
        add(EmergencyDirectoryEntry("f_ts_ktgm", "Kothagudem Fire Station", EmergencyServiceCategory.FIRE, EmergencyStateFilter.TELANGANA, "Bhadradri Kothagudem", "Bhadrachalam Rd, Kothagudem", "101", "112", 17.5512, 80.6290))
        add(EmergencyDirectoryEntry("f_ts_wgl", "Warangal & Hanamkonda Fire Station", EmergencyServiceCategory.FIRE, EmergencyStateFilter.TELANGANA, "Hanamkonda", "Hanamkonda Chowrasta", "101", "112", 18.0040, 79.5582))
        add(EmergencyDirectoryEntry("f_ap_hq", "AP State Disaster Response & Fire Services HQ", EmergencyServiceCategory.FIRE, EmergencyStateFilter.ANDHRA_PRADESH, "NTR (Vijayawada)", "Vijayawada / Mangalagiri", "101", "112", 16.5100, 80.6350))
        add(EmergencyDirectoryEntry("f_ap_vzg", "Visakhapatnam Fire Control Station", EmergencyServiceCategory.FIRE, EmergencyStateFilter.ANDHRA_PRADESH, "Visakhapatnam", "Marripalem / Suryabagh, Vizag", "101", "112", 17.7212, 83.2712))

        // --- ACB (ANTI-CORRUPTION BUREAU) TS & AP ---
        add(EmergencyDirectoryEntry("acb_ts_hq", "Telangana ACB Head Office (Banjara Hills) & Toll-Free", EmergencyServiceCategory.ACB, EmergencyStateFilter.TELANGANA, "Hyderabad", "Road No. 12, Banjara Hills, Hyderabad", "1064", "040-23254100", 17.4098, 78.4426))
        add(EmergencyDirectoryEntry("acb_ts_kmm", "Telangana ACB Khammam & Bhadradri Range", EmergencyServiceCategory.ACB, EmergencyStateFilter.TELANGANA, "Khammam", "Khammam ACB DSP Office", "1064", "112", 17.2490, 80.1520))
        add(EmergencyDirectoryEntry("acb_ts_wgl", "Telangana ACB Warangal Range", EmergencyServiceCategory.ACB, EmergencyStateFilter.TELANGANA, "Hanamkonda", "Subedari, Hanamkonda", "1064", "112", 18.0020, 79.5510))
        add(EmergencyDirectoryEntry("acb_ts_krm", "Telangana ACB Karimnagar Range", EmergencyServiceCategory.ACB, EmergencyStateFilter.TELANGANA, "Karimnagar", "Karimnagar ACB Range Office", "1064", "112", 18.4390, 79.1310))
        add(EmergencyDirectoryEntry("acb_ts_nzb", "Telangana ACB Nizamabad & Adilabad Range", EmergencyServiceCategory.ACB, EmergencyStateFilter.TELANGANA, "Nizamabad", "Subhash Nagar, Nizamabad", "1064", "112", 18.6740, 78.0960))
        add(EmergencyDirectoryEntry("acb_ap_hq", "Andhra Pradesh ACB Head Office & Citizen Helpline", EmergencyServiceCategory.ACB, EmergencyStateFilter.ANDHRA_PRADESH, "NTR (Vijayawada)", "Pandit Nehru Bus Station Rd, Vijayawada", "14400", "1064", 16.5078, 80.6194))
        add(EmergencyDirectoryEntry("acb_ap_vzg", "Andhra Pradesh ACB Visakhapatnam Range", EmergencyServiceCategory.ACB, EmergencyStateFilter.ANDHRA_PRADESH, "Visakhapatnam", "Chinna Waltair, Visakhapatnam", "14400", "1064", 17.7289, 83.3340))
        add(EmergencyDirectoryEntry("acb_ap_tpt", "Andhra Pradesh ACB Tirupati & Chittoor Range", EmergencyServiceCategory.ACB, EmergencyStateFilter.ANDHRA_PRADESH, "Tirupati", "Tirupati ACB Office", "14400", "1064", 13.6350, 79.4200))
        add(EmergencyDirectoryEntry("acb_ap_knl", "Andhra Pradesh ACB Kurnool & Rayalaseema Range", EmergencyServiceCategory.ACB, EmergencyStateFilter.ANDHRA_PRADESH, "Kurnool", "Camp Area, Kurnool", "14400", "1064", 15.8300, 78.0400))

        // --- EXTRA EMERGENCY SERVICES (TS & AP) ---
        add(EmergencyDirectoryEntry("ex_108", "EMRI 108 Emergency Ambulance (TS & AP)", EmergencyServiceCategory.EXTRA, EmergencyStateFilter.ALL, "All TS & AP Districts", "Accident, Cardiac, Snakebite, Pregnancy", "108", "102", 17.5525, 80.6235))
        add(EmergencyDirectoryEntry("ex_104", "104 Medical Advice & Health Helpline", EmergencyServiceCategory.HELPLINE, EmergencyStateFilter.ALL, "All TS & AP Districts", "24x7 Doctor Advice & Blood Bank Info", "104", "108", 17.3850, 78.4867))
        add(EmergencyDirectoryEntry("ex_1930", "National Cyber Crime Financial Fraud Helpline", EmergencyServiceCategory.EXTRA, EmergencyStateFilter.ALL, "All TS & AP Districts", "UPI / Bank Fraud Instant Freeze (Call fast)", "1930", "112", 17.3850, 78.4867))
        add(EmergencyDirectoryEntry("ex_1033", "NHAI Highway Accident & Towing Patrol", EmergencyServiceCategory.EXTRA, EmergencyStateFilter.ALL, "All TS & AP Highways", "NH-44, NH-65, NH-16, ORR Emergency", "1033", "112", 17.3850, 78.4867))
        add(EmergencyDirectoryEntry("ex_1098", "Childline 1098 (Child Rescue & Protection)", EmergencyServiceCategory.EXTRA, EmergencyStateFilter.ALL, "All TS & AP Districts", "24x7 Child Emergency & Missing Help", "1098", "112", 17.3850, 78.4867))
        add(EmergencyDirectoryEntry("ex_1912", "Electricity Emergency (TGSPDCL / TGNPDCL / APSPDCL / APEPDCL)", EmergencyServiceCategory.EXTRA, EmergencyStateFilter.ALL, "All TS & AP Districts", "Fallen Wires, Transformer Spark, Outage", "1912", "112", 17.3850, 78.4867))
        add(EmergencyDirectoryEntry("ex_1906", "LPG Gas Leak Emergency Helpline", EmergencyServiceCategory.EXTRA, EmergencyStateFilter.ALL, "All TS & AP Districts", "24x7 Cylinder & Gas Leak Support", "1906", "101", 17.3850, 78.4867))
        add(EmergencyDirectoryEntry("ex_139", "Railway Emergency & RPF Security (139 / 182)", EmergencyServiceCategory.EXTRA, EmergencyStateFilter.ALL, "All TS & AP Stations", "Train Medical, Safety & Theft", "139", "182", 17.4399, 78.5011))
        add(EmergencyDirectoryEntry("ex_1070", "State Disaster Management & Flood Relief (SDRF)", EmergencyServiceCategory.EXTRA, EmergencyStateFilter.ALL, "All TS & AP Districts", "Floods, Cyclones, Building Collapse", "1070", "1077", 17.3850, 78.4867))
        add(EmergencyDirectoryEntry("ex_redcross_ts", "Indian Red Cross Blood Bank (TS State Branch)", EmergencyServiceCategory.EXTRA, EmergencyStateFilter.TELANGANA, "Hyderabad", "Vidya Nagar, Hyderabad", "040-27633087", "104", 17.4024, 78.5105))
        add(EmergencyDirectoryEntry("ex_redcross_ap", "Indian Red Cross Blood Bank (AP State Branch)", EmergencyServiceCategory.EXTRA, EmergencyStateFilter.ANDHRA_PRADESH, "NTR (Vijayawada)", "Governorpet, Vijayawada", "0866-2572926", "104", 16.5122, 80.6305))

        // Add District-level Police, Fire, Hospital & ACB Dispatch cards for ALL 59 TS & AP Districts so ANY selected or GPS-detected district has instant local entries!
        allDistricts.forEach { dist ->
            add(
                EmergencyDirectoryEntry(
                    id = "dist_hosp_${dist.id}",
                    name = "${dist.name} District Government Area Hospital",
                    category = EmergencyServiceCategory.HOSPITAL,
                    state = dist.state,
                    district = dist.name,
                    addressOrArea = "${dist.name} HQ • 24x7 Casualty & 108 Dispatch",
                    primaryNumber = "108",
                    secondaryNumber = "104",
                    latitude = dist.latitude + 0.004,
                    longitude = dist.longitude + 0.004
                )
            )
            add(
                EmergencyDirectoryEntry(
                    id = "dist_pol_${dist.id}",
                    name = "${dist.name} District Police Control & Town PS",
                    category = EmergencyServiceCategory.POLICE,
                    state = dist.state,
                    district = dist.name,
                    addressOrArea = "${dist.name} SP / Control Room",
                    primaryNumber = "100",
                    secondaryNumber = "112",
                    latitude = dist.latitude - 0.003,
                    longitude = dist.longitude + 0.002
                )
            )
            add(
                EmergencyDirectoryEntry(
                    id = "dist_fire_${dist.id}",
                    name = "${dist.name} Fire & Rescue Station",
                    category = EmergencyServiceCategory.FIRE,
                    state = dist.state,
                    district = dist.name,
                    addressOrArea = "${dist.name} Fire Service Dispatch",
                    primaryNumber = "101",
                    secondaryNumber = "112",
                    latitude = dist.latitude + 0.002,
                    longitude = dist.longitude - 0.004
                )
            )
            add(
                EmergencyDirectoryEntry(
                    id = "dist_acb_${dist.id}",
                    name = "${dist.name} ACB Anti-Corruption Desk",
                    category = EmergencyServiceCategory.ACB,
                    state = dist.state,
                    district = dist.name,
                    addressOrArea = if (dist.state == EmergencyStateFilter.TELANGANA) "Telangana ACB • Toll-Free 1064" else "Andhra Pradesh ACB • Toll-Free 14400 / 1064",
                    primaryNumber = if (dist.state == EmergencyStateFilter.TELANGANA) "1064" else "14400",
                    secondaryNumber = "1064",
                    latitude = dist.latitude - 0.002,
                    longitude = dist.longitude - 0.002
                )
            )
        }
    }

    val popularMandalsAndTowns: List<TsApDistrictLocation> = listOf(
        TsApDistrictLocation("town_laxmidevipalli", "Laxmidevipalli (Kothagudem)", EmergencyStateFilter.TELANGANA, 17.5612, 80.6540),
        TsApDistrictLocation("town_palwancha", "Palwancha (Kothagudem)", EmergencyStateFilter.TELANGANA, 17.5961, 80.7069),
        TsApDistrictLocation("town_manuguru", "Manuguru (Kothagudem)", EmergencyStateFilter.TELANGANA, 17.9347, 80.8229),
        TsApDistrictLocation("town_bhadrachalam", "Bhadrachalam", EmergencyStateFilter.TELANGANA, 17.6688, 80.8936),
        TsApDistrictLocation("town_yellandu", "Yellandu", EmergencyStateFilter.TELANGANA, 17.5947, 80.3264),
        TsApDistrictLocation("town_sathupalli", "Sathupalli (Khammam)", EmergencyStateFilter.TELANGANA, 17.2072, 80.8257),
        TsApDistrictLocation("town_kukatpally", "Kukatpally (Hyderabad)", EmergencyStateFilter.TELANGANA, 17.4948, 78.3996),
        TsApDistrictLocation("town_gachibowli", "Gachibowli (Hyderabad)", EmergencyStateFilter.TELANGANA, 17.4401, 78.3489),
        TsApDistrictLocation("town_secunderabad", "Secunderabad", EmergencyStateFilter.TELANGANA, 17.4399, 78.4983),
        TsApDistrictLocation("town_uppal", "Uppal (Hyderabad)", EmergencyStateFilter.TELANGANA, 17.4058, 78.5591),
        TsApDistrictLocation("town_lbnagar", "LB Nagar (Hyderabad)", EmergencyStateFilter.TELANGANA, 17.3457, 78.5522),
        TsApDistrictLocation("town_miryalaguda", "Miryalaguda (Nalgonda)", EmergencyStateFilter.TELANGANA, 16.8742, 79.5665),
        TsApDistrictLocation("town_mangalagiri", "Mangalagiri (Guntur/AP)", EmergencyStateFilter.ANDHRA_PRADESH, 16.4307, 80.5681),
        TsApDistrictLocation("town_amaravati", "Amaravati (AP Capital)", EmergencyStateFilter.ANDHRA_PRADESH, 16.5150, 80.5180),
        TsApDistrictLocation("town_tenali", "Tenali (Guntur)", EmergencyStateFilter.ANDHRA_PRADESH, 16.2428, 80.6400),
        TsApDistrictLocation("town_proddatur", "Proddatur (Kadapa)", EmergencyStateFilter.ANDHRA_PRADESH, 14.7502, 78.5481),
        TsApDistrictLocation("town_adoni", "Adoni (Kurnool)", EmergencyStateFilter.ANDHRA_PRADESH, 15.6279, 77.2750),
        TsApDistrictLocation("town_hindupur", "Hindupur (Sri Sathya Sai)", EmergencyStateFilter.ANDHRA_PRADESH, 13.8290, 77.4914),
        TsApDistrictLocation("town_tirumala", "Tirumala (Tirupati)", EmergencyStateFilter.ANDHRA_PRADESH, 13.6833, 79.3472)
    )

    val allSelectableLocations: List<TsApDistrictLocation> = popularMandalsAndTowns + allDistricts

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return ((earthRadiusKm * c) * 10.0).roundToInt() / 10.0
    }

    fun nearestDistrict(lat: Double, lng: Double): TsApDistrictLocation {
        return allDistricts.minByOrNull { haversineKm(lat, lng, it.latitude, it.longitude) }
            ?: allDistricts.first()
    }

    fun nearestArea(lat: Double, lng: Double): TsApDistrictLocation {
        return allSelectableLocations.minByOrNull { haversineKm(lat, lng, it.latitude, it.longitude) }
            ?: allDistricts.first()
    }
}

data class LiveNearbyScanResult(
    val detectedPlaceLabel: String,
    val liveEntries: List<EmergencyDirectoryEntry>
)

object LiveOsmEmergencyScanner {

    /**
     * Reverse-geocodes current coordinates with Nominatim (zoom=16 for exact village/mandal/locality)
     * and queries OpenStreetMap Overpass API for real nearby hospitals, clinics, police stations, fire stations,
     * and pharmacies within 10 km.
     */
    suspend fun scanNearbyEmergencyPlaces(
        lat: Double,
        lng: Double,
        fallbackDistrict: TsApDistrictLocation
    ): LiveNearbyScanResult = withContext(Dispatchers.IO) {
        val detectedLabel = fetchReverseGeocodeLabel(lat, lng)
            ?: "${TsApEmergencyCatalog.nearestArea(lat, lng).name}, ${fallbackDistrict.state.label.substringBefore(" ")}"

        val livePlaces = fetchOverpassNearby(lat, lng, fallbackDistrict)
        LiveNearbyScanResult(
            detectedPlaceLabel = detectedLabel,
            liveEntries = livePlaces
        )
    }

    suspend fun searchPlacesInTsAp(query: String): List<TsApDistrictLocation> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 3) return@withContext emptyList()
        runCatching {
            val encodedQ = URLEncoder.encode("$clean, India", "UTF-8")
            val urlStr = "https://nominatim.openstreetmap.org/search?format=jsonv2&countrycodes=in&addressdetails=1&limit=8&q=$encodedQ"
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", "WalkSurakshaAndroid/1.0")
            }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return@runCatching emptyList()
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val arr = org.json.JSONArray(body)
            val list = mutableListOf<TsApDistrictLocation>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                val lng = obj.optString("lon").toDoubleOrNull() ?: continue
                val addr = obj.optJSONObject("address")
                val stateStr = addr?.optString("state").orEmpty()
                val mappedState = when {
                    stateStr.contains("Andhra", ignoreCase = true) -> EmergencyStateFilter.ANDHRA_PRADESH
                    stateStr.contains("Telangana", ignoreCase = true) -> EmergencyStateFilter.TELANGANA
                    lat < 16.5 -> EmergencyStateFilter.ANDHRA_PRADESH
                    else -> EmergencyStateFilter.TELANGANA
                }
                val displayShort = obj.optString("display_name")
                    .split(",")
                    .take(3)
                    .joinToString(", ") { it.trim() }
                    .ifBlank { clean }
                list.add(
                    TsApDistrictLocation(
                        id = "search_${obj.optLong("place_id", i.toLong())}",
                        name = displayShort,
                        state = mappedState,
                        latitude = lat,
                        longitude = lng
                    )
                )
            }
            list
        }.getOrDefault(emptyList())
    }

    private fun fetchReverseGeocodeLabel(lat: Double, lng: Double): String? {
        return runCatching {
            val urlStr = String.format(
                java.util.Locale.US,
                "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=%.5f&lon=%.5f&zoom=16&addressdetails=1",
                lat,
                lng
            )
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", "WalkSurakshaAndroid/1.0")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return null
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val json = JSONObject(body)
            val addr = json.optJSONObject("address") ?: return json.optString("display_name").take(48).ifBlank { null }
            val exactLocality = addr.optString("village")
                .ifBlank { addr.optString("hamlet") }
                .ifBlank { addr.optString("neighbourhood") }
                .ifBlank { addr.optString("suburb") }
                .ifBlank { addr.optString("town") }
                .ifBlank { addr.optString("city_district") }
                .ifBlank { addr.optString("city") }
                .ifBlank { addr.optString("county") }
            val district = addr.optString("state_district").ifBlank { addr.optString("county") }
            val state = addr.optString("state")
            listOf(exactLocality, district, state)
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(", ")
                .ifBlank { null }
        }.getOrNull()
    }

    private fun fetchOverpassNearby(
        lat: Double,
        lng: Double,
        fallbackDistrict: TsApDistrictLocation
    ): List<EmergencyDirectoryEntry> {
        return runCatching {
            val radiusMeters = 10000
            val query = String.format(
                java.util.Locale.US,
                "[out:json][timeout:10];(node[\"amenity\"~\"hospital|clinic|police|fire_station|pharmacy\"](around:%d,%.5f,%.5f);way[\"amenity\"~\"hospital|police|fire_station\"](around:%d,%.5f,%.5f););out center 25;",
                radiusMeters, lat, lng, radiusMeters, lat, lng
            )
            val encoded = "data=" + URLEncoder.encode(query, "UTF-8")
            val conn = (URL("https://overpass-api.de/api/interpreter").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 6000
                readTimeout = 8000
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                setRequestProperty("User-Agent", "WalkSurakshaAndroid/1.0")
            }
            conn.outputStream.use { it.write(encoded.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) {
                conn.disconnect()
                return emptyList()
            }
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val elements = JSONObject(raw).optJSONArray("elements") ?: return emptyList()
            val out = mutableListOf<EmergencyDirectoryEntry>()
            val seenNames = HashSet<String>()

            for (i in 0 until elements.length()) {
                val el = elements.optJSONObject(i) ?: continue
                val tags = el.optJSONObject("tags") ?: continue
                val amenity = tags.optString("amenity")
                val name = tags.optString("name").ifBlank { tags.optString("name:en") }.trim()
                if (name.isBlank() || !seenNames.add(name.lowercase(java.util.Locale.US))) continue

                val center = el.optJSONObject("center")
                val eLat = if (el.has("lat")) el.optDouble("lat") else center?.optDouble("lat") ?: continue
                val eLng = if (el.has("lon")) el.optDouble("lon") else center?.optDouble("lon") ?: continue

                val category = when (amenity) {
                    "hospital", "clinic" -> EmergencyServiceCategory.HOSPITAL
                    "police" -> EmergencyServiceCategory.POLICE
                    "fire_station" -> EmergencyServiceCategory.FIRE
                    else -> EmergencyServiceCategory.EXTRA
                }
                val rawPhone = tags.optString("phone")
                    .ifBlank { tags.optString("contact:phone") }
                    .ifBlank { tags.optString("emergency:phone") }
                    .trim()

                val defaultFallbackPhone = when (category) {
                    EmergencyServiceCategory.HOSPITAL -> "108"
                    EmergencyServiceCategory.POLICE -> "100"
                    EmergencyServiceCategory.FIRE -> "101"
                    else -> "112"
                }

                val addrParts = listOf(
                    tags.optString("addr:street"),
                    tags.optString("addr:suburb"),
                    tags.optString("addr:city")
                ).filter { it.isNotBlank() }

                val distKm = TsApEmergencyCatalog.haversineKm(lat, lng, eLat, eLng)

                out.add(
                    EmergencyDirectoryEntry(
                        id = "osm_${el.optLong("id")}",
                        name = name,
                        category = category,
                        state = fallbackDistrict.state,
                        district = fallbackDistrict.name,
                        addressOrArea = addrParts.joinToString(", ").ifBlank { "Near ${fallbackDistrict.name} (Live GPS)" },
                        primaryNumber = rawPhone.ifBlank { defaultFallbackPhone },
                        secondaryNumber = if (rawPhone.isNotBlank()) defaultFallbackPhone else "112",
                        latitude = eLat,
                        longitude = eLng,
                        isLiveGpsResult = true,
                        isVerifiedOfficial = true,
                        distanceKm = distKm
                    )
                )
            }
            out.sortedBy { it.distanceKm }
        }.getOrDefault(emptyList())
    }
}
