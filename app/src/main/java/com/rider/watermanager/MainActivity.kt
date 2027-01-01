package com.rider.watermanager

import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rider.watermanager.data.*
import kotlinx.coroutines.launch
import java.util.UUID

private fun riderText(value: String, language: String): String {
    if (language == "EN") return value
    val mr = mapOf(
        "Home" to "मुख्यपृष्ठ", "Schedule" to "वेळापत्रक", "Community" to "समुदाय",
        "Complaints" to "तक्रारी", "Profile" to "प्रोफाइल", "Admin" to "प्रशासन",
        "Water supply" to "पाणीपुरवठा", "Supply schedule" to "पाणीपुरवठा वेळापत्रक",
        "Community reports" to "समुदाय अहवाल", "Profile & settings" to "प्रोफाइल आणि सेटिंग्ज",
        "Admin dashboard" to "प्रशासन डॅशबोर्ड", "New complaint" to "नवीन तक्रार",
        "No complaints" to "तक्रारी नाहीत", "Dark theme" to "डार्क थीम",
        "Language" to "भाषा", "Change area" to "परिसर बदला",
        "Report a water issue" to "पाण्याच्या समस्येची तक्रार करा",
        "Share a community report" to "समुदाय अहवाल शेअर करा",
        "Your recent complaints" to "तुमच्या अलीकडील तक्रारी",
        "Enable notifications" to "सूचना सुरू करा", "Current area" to "सध्याचा परिसर",
        "Pending cloud sync" to "क्लाउड सिंक बाकी", "Submit report" to "अहवाल पाठवा",
        "No reports yet" to "अजून अहवाल नाहीत", "Confirm" to "पुष्टी करा",
        "Administrator access" to "प्रशासक प्रवेश",
        "Administrator authenticated" to "प्रशासक लॉगिन झाले",
        "Sign in" to "लॉगिन", "Sign out" to "लॉगआउट",
        "Complaint management" to "तक्रार व्यवस्थापन",
        "Report verification" to "अहवाल पडताळणी",
        "Publish supply schedule" to "पाणीपुरवठा वेळापत्रक प्रसिद्ध करा",
        "Total complaints" to "एकूण तक्रारी",
        "Close" to "बंद करा",
        "SCHEDULE PREVIEW" to "वेळापत्रक पूर्वदृश्य",
        "Published schedule • " to "प्रसिद्ध वेळापत्रक • ",
        "No confirmed schedule" to "पुष्टी केलेले वेळापत्रक नाही",
        "No official supply time has been published for this area." to "या परिसरासाठी अधिकृत पाणीपुरवठ्याची वेळ प्रसिद्ध झालेली नाही.",
        "Official supply announcements for " to "अधिकृत पाणीपुरवठा सूचना: ",
        "Resident-submitted information. It is not an official supply announcement." to "रहिवाशांनी दिलेली माहिती. ही अधिकृत पाणीपुरवठा सूचना नाही.",
        "＋ New complaint" to "＋ नवीन तक्रार",
        "Core screens are translated; some detailed messages may still appear in English." to "मुख्य स्क्रीनचे भाषांतर केले आहे; काही तपशील इंग्रजीत दिसू शकतात.",
        "Privacy • Help • About RIDER" to "गोपनीयता • मदत • RIDER बद्दल",
        "Administrator access is protected by Firebase email sign-in and the admin custom claim." to "प्रशासक प्रवेश Firebase ईमेल लॉगिन आणि admin custom claim द्वारे सुरक्षित आहे.",
        "Category" to "प्रकार",
        "Details (optional)" to "तपशील (ऐच्छिक)",
        "Save" to "जतन करा",
        "Cancel" to "रद्द करा",
        "Date (yyyy-MM-dd)" to "दिनांक (yyyy-MM-dd)",
        "Start time (HH:mm)" to "सुरुवातीची वेळ (HH:mm)",
        "End time (HH:mm)" to "समाप्तीची वेळ (HH:mm)",
        "Announcement note" to "सूचना मजकूर",
        "Save schedule" to "वेळापत्रक जतन करा",
        "Administrator sign in" to "प्रशासक लॉगिन",
        "Admin email" to "प्रशासक ईमेल",
        "Password" to "पासवर्ड",
        "Only Firebase accounts with the admin custom claim can access these controls." to "फक्त admin custom claim असलेल्या Firebase खात्यांनाच या सुविधा वापरता येतात.",
        "Notifications enabled." to "सूचना सुरू केल्या.",
        "Notification permission was not granted." to "सूचनांची परवानगी दिली नाही.",
        "Notifications are already enabled." to "सूचना आधीच सुरू आहेत.",
        "Notifications are supported on this Android version." to "या Android आवृत्तीवर सूचना उपलब्ध आहेत.",
        "Items waiting for a secure network connection" to "सुरक्षित नेटवर्कची वाट पाहणाऱ्या नोंदी",
        "Administrator signed out." to "प्रशासक लॉगआउट झाले.",
        "Stored on this device" to "या डिव्हाइसवर साठवले",
        "No official schedule published" to "अधिकृत वेळापत्रक प्रसिद्ध झालेले नाही",
        "The local sample schedule is not a confirmed supply announcement." to "स्थानिक नमुना वेळापत्रक अधिकृत पाणीपुरवठा सूचना नाही.",
        "Admin verified" to "प्रशासकाने पडताळले",
        "Resident report" to "रहिवाशांचा अहवाल",
        "Confirmations: " to "पुष्टी: ",
        "Community report confirmation saved; cloud sync queued." to "समुदाय अहवालाची पुष्टी जतन केली; क्लाउड सिंक रांगेत आहे.",
        "Tap to switch area" to "परिसर बदलण्यासाठी टॅप करा",
        "New complaints will appear here with a tracking ID." to "नवीन तक्रारी येथे ट्रॅकिंग आयडीसह दिसतील.",
        "Reports are saved offline first and synced when cloud setup is available." to "अहवाल आधी ऑफलाइन जतन होतात आणि क्लाउड उपलब्ध झाल्यावर सिंक होतात.",
        "Complaint saved. Tracking ID: " to "तक्रार जतन झाली. ट्रॅकिंग आयडी: ",
        " • Cloud sync queued" to " • क्लाउड सिंक रांगेत",
        "Community report saved. Cloud sync queued." to "समुदाय अहवाल जतन झाला. क्लाउड सिंक रांगेत आहे.",
        "Enter a valid date and an end time after the start time." to "योग्य दिनांक आणि सुरुवातीपेक्षा नंतरची समाप्ती वेळ द्या.",
        "Schedule saved locally; cloud sync queued." to "वेळापत्रक डिव्हाइसवर जतन झाले; क्लाउड सिंक रांगेत आहे.",
        "Administrator authenticated." to "प्रशासक लॉगिन झाले.",
        "Sign in failed." to "लॉगिन अयशस्वी.",
        "Signing in…" to "लॉगिन होत आहे…",
        "Submitted" to "सबमिट केले",
        "In progress" to "प्रगतीत",
        "Resolved" to "निराकरण झाले",
        "No water supply" to "पाणीपुरवठा नाही",
        "Low water pressure" to "पाण्याचा कमी दाब",
        "Pipeline leakage" to "पाइपलाइन गळती",
        "Water quality" to "पाण्याची गुणवत्ता",
        "Water quality concern" to "पाण्याच्या गुणवत्तेची समस्या",
        "Supply timing" to "पुरवठ्याची वेळ",
        "Other" to "इतर",
        "Community report" to "समुदाय अहवाल",
        "Resident-submitted information. It is not an official supply announcement." to "रहिवाशांनी दिलेली माहिती. ही अधिकृत पाणीपुरवठा सूचना नाही.",
        "Items waiting for a secure network connection" to "सुरक्षित नेटवर्कची वाट पाहणाऱ्या नोंदी",
        "Privacy • Help • About RIDER" to "गोपनीयता • मदत • RIDER बद्दल",
        "Administrator access is protected by Firebase email sign-in and the admin custom claim." to "प्रशासक प्रवेश Firebase ईमेल लॉगिन आणि admin custom claim द्वारे सुरक्षित आहे.",
        "Publish supply schedule" to "पाणीपुरवठा वेळापत्रक प्रसिद्ध करा",
        "Area: " to "परिसर: ",
        "Signing in…" to "लॉगिन होत आहे…",
        "Report a water issue" to "पाण्याच्या समस्येची तक्रार करा",
        "Share a community report" to "समुदाय अहवाल शेअर करा",
        "Privacy" to "गोपनीयता",
        "Help" to "मदत",
        "About" to "माहिती",
        "Your complaints and community reports are stored on this device first. When Firebase is configured, the app syncs the required records to your project. Do not submit passwords or sensitive personal information in report descriptions." to "तुमच्या तक्रारी आणि समुदाय अहवाल आधी या डिव्हाइसवर जतन होतात. Firebase सेट केल्यावर आवश्यक नोंदी तुमच्या प्रोजेक्टमध्ये सिंक होतात. अहवालात पासवर्ड किंवा संवेदनशील वैयक्तिक माहिती देऊ नका.",
        "Use Schedule for published supply times, Community for resident reports, Complaints to track your issue, and Profile to change language, theme, and area." to "प्रसिद्ध पाणीपुरवठ्याच्या वेळांसाठी वेळापत्रक, रहिवाशांच्या अहवालांसाठी समुदाय, तक्रारीचा मागोवा घेण्यासाठी तक्रारी आणि भाषा, थीम व परिसर बदलण्यासाठी प्रोफाइल वापरा.",
        "RIDER Water Manager helps residents view supply announcements and report local water-service issues. Community reports are not official supply announcements." to "RIDER Water Manager रहिवाशांना पाणीपुरवठ्याच्या सूचना पाहण्यास आणि स्थानिक समस्या नोंदवण्यास मदत करते. समुदाय अहवाल अधिकृत पाणीपुरवठा सूचना नाहीत."
    )
    val hi = mapOf(
        "Home" to "होम", "Schedule" to "समय-सारणी", "Community" to "समुदाय",
        "Complaints" to "शिकायतें", "Profile" to "प्रोफ़ाइल", "Admin" to "प्रशासन",
        "Water supply" to "जल आपूर्ति", "Supply schedule" to "जल आपूर्ति समय-सारणी",
        "Community reports" to "सामुदायिक रिपोर्ट", "Profile & settings" to "प्रोफ़ाइल और सेटिंग्स",
        "Admin dashboard" to "प्रशासन डैशबोर्ड", "New complaint" to "नई शिकायत",
        "No complaints" to "कोई शिकायत नहीं", "Dark theme" to "डार्क थीम",
        "Language" to "भाषा", "Change area" to "क्षेत्र बदलें",
        "Report a water issue" to "पानी की समस्या की शिकायत करें",
        "Share a community report" to "सामुदायिक रिपोर्ट साझा करें",
        "Your recent complaints" to "आपकी हाल की शिकायतें",
        "Enable notifications" to "सूचनाएं चालू करें", "Current area" to "वर्तमान क्षेत्र",
        "Pending cloud sync" to "क्लाउड सिंक बाकी", "Submit report" to "रिपोर्ट भेजें",
        "No reports yet" to "अभी तक कोई रिपोर्ट नहीं", "Confirm" to "पुष्टि करें",
        "Administrator access" to "प्रशासक प्रवेश",
        "Administrator authenticated" to "प्रशासक लॉगिन सफल",
        "Sign in" to "लॉगिन", "Sign out" to "लॉगआउट",
        "Complaint management" to "शिकायत प्रबंधन",
        "Report verification" to "रिपोर्ट सत्यापन",
        "Publish supply schedule" to "जल आपूर्ति समय-सारणी प्रकाशित करें",
        "Total complaints" to "कुल शिकायतें",
        "Close" to "बंद करें",
        "SCHEDULE PREVIEW" to "समय-सारणी पूर्वावलोकन",
        "Published schedule • " to "प्रकाशित समय-सारणी • ",
        "No confirmed schedule" to "कोई पुष्टि की गई समय-सारणी नहीं",
        "No official supply time has been published for this area." to "इस क्षेत्र के लिए आधिकारिक जल आपूर्ति समय प्रकाशित नहीं हुआ है।",
        "Official supply announcements for " to "के लिए आधिकारिक जल आपूर्ति सूचना: ",
        "Resident-submitted information. It is not an official supply announcement." to "निवासियों द्वारा दी गई जानकारी। यह आधिकारिक जल आपूर्ति सूचना नहीं है।",
        "＋ New complaint" to "＋ नई शिकायत",
        "Core screens are translated; some detailed messages may still appear in English." to "मुख्य स्क्रीन का अनुवाद किया गया है; कुछ विवरण अंग्रेज़ी में दिख सकते हैं।",
        "Privacy • Help • About RIDER" to "गोपनीयता • सहायता • RIDER के बारे में",
        "Administrator access is protected by Firebase email sign-in and the admin custom claim." to "एडमिन एक्सेस Firebase ईमेल लॉगिन और admin custom claim से सुरक्षित है।",
        "Category" to "श्रेणी",
        "Details (optional)" to "विवरण (वैकल्पिक)",
        "Save" to "सहेजें",
        "Cancel" to "रद्द करें",
        "Date (yyyy-MM-dd)" to "तारीख (yyyy-MM-dd)",
        "Start time (HH:mm)" to "शुरू होने का समय (HH:mm)",
        "End time (HH:mm)" to "समाप्ति का समय (HH:mm)",
        "Announcement note" to "सूचना विवरण",
        "Save schedule" to "समय-सारणी सहेजें",
        "Administrator sign in" to "एडमिन लॉगिन",
        "Admin email" to "एडमिन ईमेल",
        "Password" to "पासवर्ड",
        "Only Firebase accounts with the admin custom claim can access these controls." to "केवल admin custom claim वाले Firebase खाते ही इन सुविधाओं का उपयोग कर सकते हैं।",
        "Notifications enabled." to "सूचनाएं चालू हैं।",
        "Notification permission was not granted." to "सूचना की अनुमति नहीं दी गई।",
        "Notifications are already enabled." to "सूचनाएं पहले से चालू हैं।",
        "Notifications are supported on this Android version." to "इस Android संस्करण पर सूचनाएं उपलब्ध हैं।",
        "Items waiting for a secure network connection" to "सुरक्षित नेटवर्क की प्रतीक्षा में आइटम",
        "Administrator signed out." to "एडमिन लॉगआउट हो गया।",
        "Stored on this device" to "इस डिवाइस पर संग्रहीत",
        "No official schedule published" to "कोई आधिकारिक समय-सारणी प्रकाशित नहीं",
        "The local sample schedule is not a confirmed supply announcement." to "स्थानीय नमूना समय-सारणी आधिकारिक जल आपूर्ति सूचना नहीं है।",
        "Admin verified" to "एडमिन द्वारा सत्यापित",
        "Resident report" to "निवासी रिपोर्ट",
        "Confirmations: " to "पुष्टियां: ",
        "Community report confirmation saved; cloud sync queued." to "सामुदायिक रिपोर्ट की पुष्टि सहेजी गई; क्लाउड सिंक कतार में है।",
        "Tap to switch area" to "क्षेत्र बदलने के लिए टैप करें",
        "New complaints will appear here with a tracking ID." to "नई शिकायतें यहां ट्रैकिंग आईडी के साथ दिखाई देंगी।",
        "Reports are saved offline first and synced when cloud setup is available." to "रिपोर्ट पहले ऑफलाइन सहेजी जाती हैं और क्लाउड उपलब्ध होने पर सिंक होती हैं।",
        "Complaint saved. Tracking ID: " to "शिकायत सहेजी गई। ट्रैकिंग आईडी: ",
        " • Cloud sync queued" to " • क्लाउड सिंक कतार में",
        "Community report saved. Cloud sync queued." to "सामुदायिक रिपोर्ट सहेजी गई। क्लाउड सिंक कतार में है।",
        "Enter a valid date and an end time after the start time." to "सही तारीख और शुरू होने के बाद का समाप्ति समय दर्ज करें।",
        "Schedule saved locally; cloud sync queued." to "समय-सारणी डिवाइस पर सहेजी गई; क्लाउड सिंक कतार में है।",
        "Administrator authenticated." to "एडमिन लॉगिन सफल।",
        "Sign in failed." to "लॉगिन विफल।",
        "Signing in…" to "लॉगिन हो रहा है…",
        "Submitted" to "जमा किया",
        "In progress" to "प्रगति में",
        "Resolved" to "हल हो गया",
        "No water supply" to "पानी की आपूर्ति नहीं",
        "Low water pressure" to "पानी का कम दबाव",
        "Pipeline leakage" to "पाइपलाइन रिसाव",
        "Water quality" to "पानी की गुणवत्ता",
        "Water quality concern" to "पानी की गुणवत्ता की समस्या",
        "Supply timing" to "आपूर्ति का समय",
        "Other" to "अन्य",
        "Community report" to "सामुदायिक रिपोर्ट",
        "Resident-submitted information. It is not an official supply announcement." to "निवासियों द्वारा दी गई जानकारी। यह आधिकारिक जल आपूर्ति सूचना नहीं है।",
        "Items waiting for a secure network connection" to "सुरक्षित नेटवर्क की प्रतीक्षा में आइटम",
        "Privacy • Help • About RIDER" to "गोपनीयता • सहायता • RIDER के बारे में",
        "Administrator access is protected by Firebase email sign-in and the admin custom claim." to "एडमिन एक्सेस Firebase ईमेल लॉगिन और admin custom claim से सुरक्षित है।",
        "Publish supply schedule" to "जल आपूर्ति समय-सारणी प्रकाशित करें",
        "Area: " to "क्षेत्र: ",
        "Signing in…" to "लॉगिन हो रहा है…",
        "Report a water issue" to "पानी की समस्या की शिकायत करें",
        "Share a community report" to "सामुदायिक रिपोर्ट साझा करें",
        "Privacy" to "गोपनीयता",
        "Help" to "सहायता",
        "About" to "जानकारी",
        "Your complaints and community reports are stored on this device first. When Firebase is configured, the app syncs the required records to your project. Do not submit passwords or sensitive personal information in report descriptions." to "आपकी शिकायतें और सामुदायिक रिपोर्ट पहले इस डिवाइस पर सहेजी जाती हैं। Firebase सेट होने पर आवश्यक रिकॉर्ड आपके प्रोजेक्ट में सिंक होते हैं। रिपोर्ट में पासवर्ड या संवेदनशील व्यक्तिगत जानकारी न दें।",
        "Use Schedule for published supply times, Community for resident reports, Complaints to track your issue, and Profile to change language, theme, and area." to "प्रकाशित जल आपूर्ति समय के लिए समय-सारणी, निवासियों की रिपोर्ट के लिए समुदाय, शिकायत का पता लगाने के लिए शिकायतें और भाषा, थीम व क्षेत्र बदलने के लिए प्रोफ़ाइल का उपयोग करें।",
        "RIDER Water Manager helps residents view supply announcements and report local water-service issues. Community reports are not official supply announcements." to "RIDER Water Manager निवासियों को जल आपूर्ति सूचनाएं देखने और स्थानीय समस्याएं दर्ज करने में मदद करता है। सामुदायिक रिपोर्ट आधिकारिक जल आपूर्ति सूचनाएं नहीं हैं।"
    )
    return (if (language == "MR") mr else hi)[value] ?: value
}

private val RiderBlue = androidx.compose.ui.graphics.Color(0xFF0A2540)
private val RiderAqua = androidx.compose.ui.graphics.Color(0xFF00B4D8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RiderWaterManagerApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RiderWaterManagerApp() {
    val context = LocalContext.current
    val dao = remember { WaterDatabase.get(context).waterDao() }
    val online = remember { WaterOnlineGateway(context) }
    val scope = rememberCoroutineScope()
    var notice by remember { mutableStateOf("") }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notice = if (granted) "Notifications enabled." else "Notification permission was not granted."
    }
    val complaints by dao.observeComplaints().collectAsState(initial = emptyList())
    val reports by dao.observeReports().collectAsState(initial = emptyList())
    val pendingSyncCount by dao.observePendingSyncCount().collectAsState(initial = 0)
    var tab by remember { mutableIntStateOf(0) }
    var area by remember { mutableStateOf("Surgana • W4") }
    val supplyEvents by dao.observeSupply(area).collectAsState(initial = emptyList())
    var dark by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf("EN") }
    var adminMode by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("No water supply") }
    var description by remember { mutableStateOf("") }
    var adminEmail by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var adminBusy by remember { mutableStateOf(false) }
    var adminMessage by remember { mutableStateOf("") }
    var supplyStart by remember { mutableStateOf("06:30") }
    var supplyEnd by remember { mutableStateOf("08:00") }
    var supplyDate by remember { mutableStateOf(java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())) }
    var supplyNote by remember { mutableStateOf("") }
    var settingsLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        WaterSyncScheduler.enqueue(context)
        if (online.isConfigured()) {
            com.google.firebase.messaging.FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    scope.launch { runCatching { online.registerDeviceToken(token) } }
                }
        }
        area = dao.getSetting("area") ?: area
        dark = dao.getSetting("dark") == "true"
        language = dao.getSetting("language") ?: "EN"
        settingsLoaded = true
    }
    LaunchedEffect(area, dark, language, settingsLoaded) {
        if (settingsLoaded) {
            dao.saveSetting(AppSettingEntity("area", area))
            dao.saveSetting(AppSettingEntity("dark", dark.toString()))
            dao.saveSetting(AppSettingEntity("language", language))
        }
    }
    LaunchedEffect(area) {
        if (online.isConfigured()) {
            runCatching { online.fetchSupply(area) }.getOrDefault(emptyList()).forEach { event ->
                dao.saveSupply(event)
            }
        }
    }
    LaunchedEffect(adminMode) {
        if (online.isConfigured()) {
            runCatching { online.fetchComplaints(adminMode) }.getOrDefault(emptyList()).forEach { item ->
                dao.saveComplaint(item)
            }
            runCatching { online.fetchCommunityReports() }.getOrDefault(emptyList()).forEach { item ->
                dao.saveReport(item)
            }
        }
    }

    val scheme = if (dark) darkColorScheme(primary = RiderAqua, secondary = RiderAqua) else lightColorScheme(primary = RiderBlue, secondary = RiderAqua)
    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("RIDER Water Manager", fontWeight = FontWeight.ExtraBold) },
                    actions = {
                        TextButton(onClick = { area = if (area.endsWith("W4")) "Surgana • W2" else "Surgana • W4" }) {
                            Text(area, fontSize = 11.sp)
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    val labels = listOf("Home", "Schedule", "Community", "Complaints", "Profile", "Admin").map { riderText(it, language) }
                    val icons = listOf(Icons.Default.Home, Icons.Default.CalendarMonth, Icons.Default.Groups, Icons.Default.ReportProblem, Icons.Default.Person, Icons.Default.AdminPanelSettings)
                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(selected = tab == index, onClick = { tab = index }, icon = { Icon(icons[index], label) }, label = { Text(label, fontSize = 9.sp) })
                    }
                }
            },
            snackbarHost = { SnackbarHost(remember { SnackbarHostState() }) }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    if (notice.isNotBlank()) {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Text(riderText(notice, language), Modifier.fillMaxWidth().padding(12.dp), fontSize = 12.sp)
                        }
                    }
                }
                when (tab) {
                    0 -> {
                        item { Text(riderText("Water supply", language), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = RiderBlue), shape = RoundedCornerShape(22.dp)) {
                                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                                    Text(riderText("SCHEDULE PREVIEW", language), color = RiderAqua, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Spacer(Modifier.height(12.dp))
                                    val nextSupply = supplyEvents.firstOrNull { it.endsAt >= System.currentTimeMillis() }
                                    if (nextSupply != null) {
                                        Text(
                                            java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(nextSupply.startsAt)) +
                                                " – " + java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(nextSupply.endsAt)),
                                            color = androidx.compose.ui.graphics.Color.White,
                                            fontSize = 25.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(riderText("Published schedule • ", language) + java.text.SimpleDateFormat("EEE, dd MMM", java.util.Locale.getDefault()).format(java.util.Date(nextSupply.startsAt)), color = androidx.compose.ui.graphics.Color.LightGray, fontSize = 12.sp)
                                    } else {
                                        Text(riderText("No confirmed schedule", language), color = androidx.compose.ui.graphics.Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                        Text(riderText("No official supply time has been published for this area.", language), color = androidx.compose.ui.graphics.Color.LightGray, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        item { Button(onClick = { tab = 3; dialog = "complaint" }, modifier = Modifier.fillMaxWidth()) { Text(riderText("Report a water issue", language)) } }
                        item { OutlinedButton(onClick = { tab = 2; dialog = "report" }, modifier = Modifier.fillMaxWidth()) { Text(riderText("Share a community report", language)) } }
                        item { Text(riderText("Your recent complaints", language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                        items(complaints.take(3), key = { it.id }) { ComplaintCard(it, language) }
                    }
                    1 -> {
                        item { Text(riderText("Supply schedule", language), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                        item { Text(riderText("Official supply announcements for ", language) + area, fontSize = 12.sp) }
                        if (supplyEvents.isEmpty()) {
                            item { EmptyCard(riderText("No official schedule published", language), riderText("The local sample schedule is not a confirmed supply announcement.", language)) }
                        } else {
                            items(supplyEvents, key = { it.id }) { event ->
                                InfoCard(
                                    java.text.SimpleDateFormat("EEE, dd MMM", java.util.Locale.getDefault()).format(java.util.Date(event.startsAt)),
                                    java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(event.startsAt)) + " – " + java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(event.endsAt)),
                                    riderText(event.status, language) + if (event.note.isBlank()) "" else " • " + event.note,
                                    language
                                )
                            }
                        }
                    }
                    2 -> {
                        item { Text(riderText("Community reports", language), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                        item { Text(riderText("Resident-submitted information. It is not an official supply announcement.", language), fontSize = 12.sp) }
                        item { Button(onClick = { category = "Low water pressure"; description = ""; dialog = "report" }, modifier = Modifier.fillMaxWidth()) { Text("＋ " + riderText("Submit report", language)) } }
                        if (reports.isEmpty()) item { EmptyCard(riderText("No reports yet", language), riderText("Reports are saved offline first and synced when cloud setup is available.", language)) }
                        items(reports, key = { it.id }) { report ->
                            Card {
                                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(riderText(report.category, language), fontWeight = FontWeight.Bold)
                                    Text(report.area + " • " + riderText(if (report.verified) "Admin verified" else "Resident report", language), fontSize = 11.sp)
                                    if (report.description.isNotBlank()) Text(report.description, fontSize = 13.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(riderText("Confirmations: ", language) + report.confirmations, Modifier.weight(1f), color = RiderAqua, fontSize = 12.sp)
                                        TextButton(onClick = {
                                            scope.launch {
                                                dao.confirmReportAndQueue(report.id, SyncQueueEntity(
                                                    id = "confirm-" + UUID.randomUUID().toString(),
                                                    kind = "report_confirm",
                                                    category = "",
                                                    description = "",
                                                    area = report.area,
                                                    targetId = report.id
                                                ))
                                                WaterSyncScheduler.enqueue(context)
                                                notice = "Community report confirmation saved; cloud sync queued."
                                            }
                                        }) { Text(riderText("Confirm", language)) }
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        item { Text(riderText("Complaints", language), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                        item { Button(onClick = { category = "No water supply"; description = ""; dialog = "complaint" }, modifier = Modifier.fillMaxWidth()) { Text(riderText("＋ New complaint", language)) } }
                        if (complaints.isEmpty()) item { EmptyCard(riderText("No complaints", language), riderText("New complaints will appear here with a tracking ID.", language)) }
                        items(complaints, key = { it.id }) { ComplaintCard(it, language) }
                    }
                    4 -> {
                        item { Text(riderText("Profile & settings", language), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                        item { InfoCard(riderText("Current area", language), area, riderText("Tap to switch area", language), language) }
                        item { OutlinedButton(onClick = { area = if (area.endsWith("W4")) "Surgana • W2" else "Surgana • W4" }, modifier = Modifier.fillMaxWidth()) { Text(riderText("Change area", language)) } }
                        item { Row(verticalAlignment = Alignment.CenterVertically) { Text(riderText("Dark theme", language), Modifier.weight(1f)); Switch(dark, onCheckedChange = { dark = it }) } }
                        item { Text(riderText("Language", language), fontWeight = FontWeight.Bold) }
                        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("EN", "MR", "HI").forEach { code -> FilterChip(selected = language == code, onClick = { language = code }, label = { Text(code) }) } } }
                        item {
                            OutlinedButton(onClick = {
                                if (!Settings.canDrawOverlays(context)) {
                                    context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName)))
                                } else {
                                    ContextCompat.startForegroundService(context, Intent(context, BuildMonitorOverlayService::class.java))
                                }
                            }, modifier = Modifier.fillMaxWidth()) {
                                Text("Start floating live build monitor")
                            }
                        }
                        item {
                            OutlinedButton(onClick = {
                                if (Build.VERSION.SDK_INT >= 33) {
                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                                        notice = "Notifications are already enabled."
                                    } else {
                                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    notice = "Notifications are supported on this Android version."
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text(riderText("Enable notifications", language)) }
                        }
                        item { InfoCard(riderText("Pending cloud sync", language), pendingSyncCount.toString(), riderText("Items waiting for a secure network connection", language), language) }
                        item { TextButton(onClick = { dialog = "about" }) { Text(riderText("Privacy • Help • About RIDER", language)) } }
                    }
                    else -> {
                        item { Text(riderText("Admin dashboard", language), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
                        item { Text(riderText("Administrator access is protected by Firebase email sign-in and the admin custom claim.", language), fontSize = 12.sp) }
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(riderText(if (adminMode) "Administrator authenticated" else "Administrator access", language), Modifier.weight(1f))
                                if (adminMode) TextButton(onClick = { online.signOut(); adminMode = false; notice = "Administrator signed out." }) { Text(riderText("Sign out", language)) }
                                else Button(onClick = { dialog = "admin_login" }) { Text(riderText("Sign in", language)) }
                            }
                        }
                        item { InfoCard(riderText("Total complaints", language), complaints.size.toString(), riderText("Stored on this device", language), language) }
                        item { InfoCard(riderText("Community reports", language), reports.size.toString(), riderText("Stored on this device", language), language) }
                        if (adminMode) {
                            item { Text(riderText("Complaint management", language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                            items(complaints, key = { "admin-" + it.id }) { c ->
                                Card {
                                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                        Text(c.id, color = RiderAqua, fontWeight = FontWeight.Bold)
                                        Text(riderText(c.category, language) + " • " + c.area)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf("Submitted", "In progress", "Resolved").forEach { status ->
                                                TextButton(onClick = {
                                                    scope.launch {
                                                        dao.updateComplaintStatusAndQueue(c.id, status, SyncQueueEntity(
                                                            id = "admin-status-" + UUID.randomUUID().toString(),
                                                            kind = "complaint_status",
                                                            category = "",
                                                            description = "",
                                                            area = c.area,
                                                            targetId = c.id,
                                                            value = status
                                                        ))
                                                        WaterSyncScheduler.enqueue(context)
                                                        notice = "Updated " + c.id + " locally; cloud sync queued."
                                                    }
                                                }) { Text(riderText(status, language), fontSize = 10.sp) }
                                            }
                                        }
                                    }
                                }
                            }
                            item { Text(riderText("Report verification", language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                            items(reports, key = { "verify-" + it.id }) { report ->
                                Card {
                                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) { Text(report.category, fontWeight = FontWeight.Bold); Text(report.area, fontSize = 11.sp) }
                                        Checkbox(checked = report.verified, onCheckedChange = { checked ->
                                            scope.launch {
                                                dao.verifyReportAndQueue(report.id, checked, SyncQueueEntity(
                                                    id = "admin-verify-" + UUID.randomUUID().toString(),
                                                    kind = "report_verify",
                                                    category = "",
                                                    description = "",
                                                    area = report.area,
                                                    targetId = report.id,
                                                    value = checked.toString()
                                                ))
                                                WaterSyncScheduler.enqueue(context)
                                                notice = "Report verification saved locally; cloud sync queued."
                                            }
                                        })
                                    }
                                }
                            }
                            item { Button(onClick = { dialog = "supply" }, modifier = Modifier.fillMaxWidth()) { Text("＋ " + riderText("Publish supply schedule", language)) } }
                        }
                    }
                }
            }
        }

        if (dialog == "complaint" || dialog == "report") {
            val isComplaint = dialog == "complaint"
            AlertDialog(
                onDismissRequest = { dialog = "" },
                title = { Text(riderText(if (isComplaint) "New complaint" else "Community report", language)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(riderText("Category", language), fontWeight = FontWeight.SemiBold)
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                            OutlinedTextField(value = riderText(category, language), onValueChange = {}, readOnly = true, modifier = Modifier.menuAnchor().fillMaxWidth(), trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                (if (isComplaint) listOf("No water supply", "Low water pressure", "Pipeline leakage", "Water quality", "Other") else listOf("Low water pressure", "Pipeline leakage", "Water quality concern", "Supply timing", "Other")).forEach { option ->
                                    DropdownMenuItem(text = { Text(riderText(option, language)) }, onClick = { category = option; expanded = false })
                                }
                            }
                        }
                        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(riderText("Details (optional)", language)) }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                        Text(riderText("Area: ", language) + area, fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val id = (if (isComplaint) "RWM-" else "RWR-") + UUID.randomUUID().toString().take(8).uppercase()
                        scope.launch {
                            if (isComplaint) {
                                val item = ComplaintEntity(id, category, description.trim(), area)
                                dao.saveComplaintAndQueue(item, SyncQueueEntity(id, "complaint", category, description.trim(), area))
                                WaterSyncScheduler.enqueue(context)
                                notice = "Complaint saved. Tracking ID: " + id + " • Cloud sync queued"
                            } else {
                                dao.saveReportAndQueue(
                                    CommunityReportEntity(id, category, description.trim(), area),
                                    SyncQueueEntity(id, "report", category, description.trim(), area)
                                )
                                WaterSyncScheduler.enqueue(context)
                                notice = "Community report saved. Cloud sync queued."
                            }
                            description = ""
                            dialog = ""
                        }
                    }) { Text(riderText("Save", language)) }
                },
                dismissButton = { TextButton(onClick = { dialog = "" }) { Text(riderText("Cancel", language)) } }
            )
        }

        if (dialog == "supply") {
            AlertDialog(
                onDismissRequest = { dialog = "" },
                title = { Text(riderText("Publish supply schedule", language)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(riderText("Area: ", language) + area, fontSize = 12.sp)
                        OutlinedTextField(value = supplyDate, onValueChange = { supplyDate = it }, label = { Text(riderText("Date (yyyy-MM-dd)", language)) }, singleLine = true)
                        OutlinedTextField(value = supplyStart, onValueChange = { supplyStart = it }, label = { Text(riderText("Start time (HH:mm)", language)) }, singleLine = true)
                        OutlinedTextField(value = supplyEnd, onValueChange = { supplyEnd = it }, label = { Text(riderText("End time (HH:mm)", language)) }, singleLine = true)
                        OutlinedTextField(value = supplyNote, onValueChange = { supplyNote = it }, label = { Text(riderText("Announcement note", language)) })
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val parser = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).apply { isLenient = false }
                        val start = runCatching { parser.parse("$supplyDate $supplyStart")?.time }.getOrNull()
                        val end = runCatching { parser.parse("$supplyDate $supplyEnd")?.time }.getOrNull()
                        if (start == null || end == null || end <= start) {
                            notice = "Enter a valid date and an end time after the start time."
                        } else {
                            scope.launch {
                                val event = SupplyEventEntity(UUID.randomUUID().toString(), area, "Published", start, end, supplyNote.trim())
                                dao.saveSupplyAndQueue(event, SyncQueueEntity(
                                    id = "supply-" + event.id,
                                    kind = "supply",
                                    category = "",
                                    description = "",
                                    area = event.area,
                                    createdAt = event.updatedAt,
                                    targetId = event.id,
                                    value = event.status,
                                    startsAt = event.startsAt,
                                    endsAt = event.endsAt,
                                    note = event.note
                                ))
                                WaterSyncScheduler.enqueue(context)
                                notice = "Schedule saved locally; cloud sync queued."
                                dialog = ""
                            }
                        }
                    }) { Text(riderText("Save schedule", language)) }
                },
                dismissButton = { TextButton(onClick = { dialog = "" }) { Text(riderText("Cancel", language)) } }
            )
        }

        if (dialog == "about") {
            AlertDialog(
                onDismissRequest = { dialog = "" },
                title = { Text("RIDER Water Manager") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(riderText("Privacy", language))
                        Text(riderText("Your complaints and community reports are stored on this device first. When Firebase is configured, the app syncs the required records to your project. Do not submit passwords or sensitive personal information in report descriptions.", language))
                        Text(riderText("Help", language))
                        Text(riderText("Use Schedule for published supply times, Community for resident reports, Complaints to track your issue, and Profile to change language, theme, and area.", language))
                        Text(riderText("About", language))
                        Text(riderText("RIDER Water Manager helps residents view supply announcements and report local water-service issues. Community reports are not official supply announcements.", language))
                    }
                },
                confirmButton = {
                    TextButton(onClick = { dialog = "" }) { Text(riderText("Close", language)) }
                }
            )
        }

        if (dialog == "admin_login") {
            AlertDialog(
                onDismissRequest = { if (!adminBusy) dialog = "" },
                title = { Text(riderText("Administrator sign in", language)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = adminEmail,
                            onValueChange = { adminEmail = it },
                            label = { Text(riderText("Admin email", language)) },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = adminPassword,
                            onValueChange = { adminPassword = it },
                            label = { Text(riderText("Password", language)) },
                            singleLine = true,
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                        )
                        if (adminMessage.isNotBlank()) Text(adminMessage, color = MaterialTheme.colorScheme.error)
                        Text(riderText("Only Firebase accounts with the admin custom claim can access these controls.", language), fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    TextButton(enabled = !adminBusy && adminEmail.isNotBlank() && adminPassword.isNotBlank(), onClick = {
                        adminBusy = true
                        adminMessage = ""
                        scope.launch {
                            try {
                                online.signInAdmin(adminEmail.trim(), adminPassword)
                                adminMode = true
                                dialog = ""
                                adminPassword = ""
                                notice = "Administrator authenticated."
                            } catch (error: Exception) {
                                adminMessage = error.message ?: "Sign in failed."
                            } finally {
                                adminBusy = false
                            }
                        }
                    }) { Text(riderText(if (adminBusy) "Signing in…" else "Sign in", language)) }
                },
                dismissButton = { TextButton(enabled = !adminBusy, onClick = { dialog = "" }) { Text(riderText("Cancel", language)) } }
            )
        }
    }
}

@Composable
private fun ComplaintCard(item: ComplaintEntity, language: String) {
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(item.id, color = RiderAqua, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text(riderText(item.category, language), fontWeight = FontWeight.SemiBold)
            if (item.description.isNotBlank()) Text(item.description, fontSize = 12.sp)
            Text(item.area + " • " + riderText(item.status, language), color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String, note: String, language: String = "EN") {
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(riderText(title, language), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text(riderText(note, language), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EmptyCard(title: String, body: String) {
    Card { Column(Modifier.fillMaxWidth().padding(20.dp)) { Text(title, fontWeight = FontWeight.Bold); Text(body, fontSize = 12.sp) } }
}
