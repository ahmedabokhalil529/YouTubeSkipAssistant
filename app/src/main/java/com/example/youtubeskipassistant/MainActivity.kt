package com.example.youtubeskipassistant

import android.os.Bundle
import android.provider.Settings
import android.content.Intent
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                SkipHome()
            }
        }
    }
}

@Composable
fun SkipHome() {
    val context = LocalContext.current

    var serviceEnabled by remember { mutableStateOf(false) }

    fun checkService(): Boolean {
        val manager = context.getSystemService(
            AccessibilityManager::class.java
        )

        return manager
            .getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_ALL_MASK
            )
            .any {
                it.resolveInfo.serviceInfo.packageName ==
                        context.packageName &&
                        it.resolveInfo.serviceInfo.name.endsWith(
                            "SkipAccessibilityService"
                        )
            }
    }

    LaunchedEffect(Unit) {
        while (true) {
            serviceEnabled = checkService()
            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "YouTubeSkip",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "ASSISTANT V2",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(Modifier.height(40.dp))

        Text(
            if (serviceEnabled) "●" else "●",
            fontSize = 65.sp,
            color = if (serviceEnabled)
                Color(0xFF16A34A) else Color(0xFFDC2626)
        )

        Text(
            if (serviceEnabled)
                "الأداة مفعّلة"
            else
                "الأداة غير مفعّلة",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            if (serviceEnabled)
                "خدمة التخطي مفعّلة في إعدادات الهاتف"
            else
                "فعّل خدمة إمكانية الوصول لتشغيل الأداة",
            textAlign = TextAlign.Center,
            color = Color.Gray
        )

        Spacer(Modifier.height(35.dp))

        Button(
            onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("إعدادات إمكانية الوصول")
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                serviceEnabled = checkService()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("تحديث الحالة")
        }

        Spacer(Modifier.height(30.dp))

        Text(
            "Made for easier YouTube ad skipping",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}
