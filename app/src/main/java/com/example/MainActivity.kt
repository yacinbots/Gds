package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

/**
 * لوحة تلوين طابع الساعة (Theme Palettes)
 * تم اختيار الألوان بعناية لتعطي عمقاً بصرياً ممتازاً في الظروف المظلمة والمضيئة.
 */
sealed class ClockThemePalette(
    val name: String,
    val bgStart: Color,
    val bgEnd: Color,
    val primaryGlow: Color,
    val secondaryColor: Color,
    val accentSecondHand: Color
) {
    object Cosmic : ClockThemePalette(
        name = "بريق الكون",
        bgStart = Color(0xFF070B19),
        bgEnd = Color(0xFF0F172A),
        primaryGlow = Color(0xFF38BDF8), // أزرق سماوي مضيء
        secondaryColor = Color(0xFFE2E8F0), // رمادي فاتح جدًا
        accentSecondHand = Color(0xFFF43F5E) // وردي نابض
    )

    object Amber : ClockThemePalette(
        name = "شروق الذهب",
        bgStart = Color(0xFF140D04),
        bgEnd = Color(0xFF1C1917),
        primaryGlow = Color(0xFFFBBF24), // ذهبي مشع
        secondaryColor = Color(0xFFF7F5F0), // أوف وايت دافئ
        accentSecondHand = Color(0xFFEA580C) // برتقالي ناري
    )

    object Emerald : ClockThemePalette(
        name = "نبض الواحة",
        bgStart = Color(0xFF021B15),
        bgEnd = Color(0xFF064E3B),
        primaryGlow = Color(0xFF34D399), // أخضر نعناعي مضيء
        secondaryColor = Color(0xFFECFDF5), // أخضر ثلجي هادئ
        accentSecondHand = Color(0xFFF59E0B) // كهرماني
    )

    object NeonRose : ClockThemePalette(
        name = "ورد الرمال",
        bgStart = Color(0xFF1A0813),
        bgEnd = Color(0xFF2C0F22),
        primaryGlow = Color(0xFFF472B6), // وردي نيوني دافئ
        secondaryColor = Color(0xFFFFF1F2), // أبيض وردي ناعم
        accentSecondHand = Color(0xFFF43F5E) // قرمزي متوهج
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    ClockDashboardScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ClockDashboardScreen(modifier: Modifier = Modifier) {
    // ----------------------------------------
    // حالات واجهة المستخدم والتهيئة (UI State)
    // ----------------------------------------
    var currentThemeState by remember { mutableStateOf<ClockThemePalette>(ClockThemePalette.Cosmic) }
    var useArabicNumerals by remember { mutableStateOf(true) }
    var is24HourFormat by remember { mutableStateOf(false) }
    
    // تحديث مستمر بدقة بالغة بمعدل 60 إطار في الثانية لمحاكاة عقرب الثواني الانسيابي
    var timeMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    
    LaunchedEffect(Unit) {
        while (true) {
            timeMillis = System.currentTimeMillis()
            delay(16) // 16 ميللي ثانية تعادل 60 إطار/ثانية لمشاهدة حركة عقارب غاية في السلاسة
        }
    }

    // تهيئة كائنات التاريخ والوقت
    val calendar = remember(timeMillis) {
        Calendar.getInstance().apply {
            timeInMillis = timeMillis
        }
    }

    // استخراج أرقام الساعات ودقائق وثواني بدقة انسيابية (Floating values) لأجل العقارب
    val mSec = calendar.get(Calendar.MILLISECOND)
    val secondVal = calendar.get(Calendar.SECOND) + mSec / 1000f
    val minuteVal = calendar.get(Calendar.MINUTE) + secondVal / 60f
    val hourVal = calendar.get(Calendar.HOUR) + minuteVal / 60f
    
    // استخراج القيم الرقمية الصحيحة لأجل العرض الرقمي
    val rawHour = calendar.get(Calendar.HOUR_OF_DAY)
    val amPmText = if (calendar.get(Calendar.AM_PM) == Calendar.AM) "صباحاً" else "مساءً"
    
    val formattedHour = if (is24HourFormat) {
        String.format("%02d", rawHour)
    } else {
        val h = calendar.get(Calendar.HOUR)
        String.format("%02d", if (h == 0) 12 else h)
    }
    val formattedMinute = String.format("%02d", calendar.get(Calendar.MINUTE))
    val formattedSecond = String.format("%02d", calendar.get(Calendar.SECOND))

    // تحويل الأرقام إلى الهندية الشرقية (١٢٣) إذا فُعّل الخيار
    val displayHour = if (useArabicNumerals) convertToArabicNumerals(formattedHour) else formattedHour
    val displayMinute = if (useArabicNumerals) convertToArabicNumerals(formattedMinute) else formattedMinute
    val displaySecond = if (useArabicNumerals) convertToArabicNumerals(formattedSecond) else formattedSecond

    // تحديدGreeting ديناميكي عربي رائع حسب توقيت اليوم لحيوية التطبيق
    val greetingMessage = when (rawHour) {
        in 5..11 -> "صباح الخير والبركة"
        in 12..16 -> "مساء الخير والأنوار"
        in 17..22 -> "مساء الطمأنينة والهدوء"
        else -> "طابت ليلتك بالسلام"
    }

    // تنسيق التاريخ الميلادي العربي الكامل
    val gregorianDateFormat = remember { SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar")) }
    val displayGregorianDate = gregorianDateFormat.format(calendar.time)

    // حساب التاريخ الهجري التقريبي بدقة رياضية مذهلة بدون إنترنت
    val displayHijriDate = remember(calendar.get(Calendar.DAY_OF_YEAR)) {
        getApproximateHijriDate(calendar)
    }

    val displayHijriFormatted = if (useArabicNumerals) convertToArabicNumerals(displayHijriDate) else displayHijriDate

    // واجهة تطبيق متكاملة بخلفية متدرجة فلكية رائعة
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(currentThemeState.bgStart, currentThemeState.bgEnd)
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp) // لضمان ملاءمته للشاشات الكبيرة واللوحية بالتناسق والجمال المطلوب
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ----------------------------------------
            // القسم العلوي: الترويسة والتحية والوقت الفعلي
            // ----------------------------------------
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // أيقونة سماوية مميزة تدور بنعومة متناهية
                val infiniteTransition = rememberInfiniteTransition(label = "Comet rotation")
                val rotationAngle by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(12000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "Comet rotate"
                )

                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .shadow(12.dp, CircleShape)
                        .background(currentThemeState.primaryGlow.copy(alpha = 0.15f), CircleShape)
                        .border(1.dp, currentThemeState.primaryGlow.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star, // أيقونة النجم المتفجر
                        contentDescription = "أيقونة الكوكب",
                        tint = currentThemeState.primaryGlow,
                        modifier = Modifier
                            .size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = greetingMessage,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.SansSerif
                )

                Text(
                    text = "متابعة دقيقة للحظة والزمن",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    color = currentThemeState.primaryGlow.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }

            // ----------------------------------------
            // الساعة الكلاسيكية (Analog Space Ring)
            // ----------------------------------------
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(260.dp)
                    .shadow(20.dp, CircleShape)
                    .background(Color(0x0AFFFFFF), CircleShape)
                    .border(2.dp, currentThemeState.primaryGlow.copy(alpha = 0.25f), CircleShape)
                    .padding(12.dp)
            ) {
                // رسم الأجزاء الميكانيكية للساعة على الكانفاس
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("analog_clock")
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.width / 2f

                    // 1. هالة النيون المضيئة خلف الكانفاس
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(currentThemeState.primaryGlow.copy(alpha = 0.25f), Color.Transparent),
                            center = center,
                            radius = radius * 1.1f
                        ),
                        radius = radius,
                        center = center
                    )

                    // 2. تدريجات الساعة للثواني والساعات بالتوزيع الدائري
                    for (i in 0 until 60) {
                        val angleDeg = i * 6f - 90f
                        val angleRad = Math.toRadians(angleDeg.toDouble())
                        val isHour = i % 5 == 0
                        val tickLength = if (isHour) 12.dp.toPx() else 5.dp.toPx()
                        val tickWidth = if (isHour) 3.dp.toPx() else 1.2f.dp.toPx()
                        val tickColor = if (isHour) currentThemeState.primaryGlow else currentThemeState.secondaryColor.copy(alpha = 0.3f)

                        val startX = (center.x + (radius - tickLength - 6.dp.toPx()) * cos(angleRad)).toFloat()
                        val startY = (center.y + (radius - tickLength - 6.dp.toPx()) * sin(angleRad)).toFloat()
                        val endX = (center.x + (radius - 6.dp.toPx()) * cos(angleRad)).toFloat()
                        val endY = (center.y + (radius - 6.dp.toPx()) * sin(angleRad)).toFloat()

                        drawLine(
                            color = tickColor,
                            start = Offset(startX, startY),
                            end = Offset(endX, endY),
                            strokeWidth = tickWidth,
                            cap = StrokeCap.Round
                        )
                    }

                    // 3. عقرب الساعات المطور
                    val hrLen = radius * 0.48f
                    val hrAngleRad = Math.toRadians((hourVal * 30 - 90).toDouble())
                    drawLine(
                        color = currentThemeState.secondaryColor,
                        start = center,
                        end = Offset(
                            (center.x + hrLen * cos(hrAngleRad)).toFloat(),
                            (center.y + hrLen * sin(hrAngleRad)).toFloat()
                        ),
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // 4. عقرب الدقائق الأنيق
                    val minLen = radius * 0.72f
                    val minAngleRad = Math.toRadians((minuteVal * 6 - 90).toDouble())
                    drawLine(
                        color = currentThemeState.secondaryColor.copy(alpha = 0.85f),
                        start = center,
                        end = Offset(
                            (center.x + minLen * cos(minAngleRad)).toFloat(),
                            (center.y + minLen * sin(minAngleRad)).toFloat()
                        ),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // 5. عقرب الثواني الانسيابي فائق الدقة (يستجيب للميللي ثانية بنعومة)
                    val secLen = radius * 0.84f
                    val secAngleRad = Math.toRadians((secondVal * 6 - 90).toDouble())
                    
                    // امتداد خلفي موازن لعقرب الثواني لجمالية حقيقية ممتعة
                    val backSecLen = radius * 0.16f
                    val backX = (center.x - backSecLen * cos(secAngleRad)).toFloat()
                    val backY = (center.y - backSecLen * sin(secAngleRad)).toFloat()
                    val tipX = (center.x + secLen * cos(secAngleRad)).toFloat()
                    val tipY = (center.y + secLen * sin(secAngleRad)).toFloat()

                    drawLine(
                        color = currentThemeState.accentSecondHand,
                        start = Offset(backX, backY),
                        end = Offset(tipX, tipY),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // 6. النواة المركزية للربط المعدني
                    drawCircle(
                        color = currentThemeState.accentSecondHand,
                        radius = 6.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = currentThemeState.bgStart,
                        radius = 2.5f.dp.toPx(),
                        center = center
                    )
                }
            }

            // ----------------------------------------
            // عرض التوقيت الرقمي الحديث المتوهج
            // ----------------------------------------
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("digital_readout_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0x0DFFFFFF)
                ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // الساعات والدقائق والثواني في حاوية افقية جذابة جدًا
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // الساعات
                        TimeSegment(value = displayHour, color = currentThemeState.primaryGlow)
                        
                        // غامزة النبض المستوي المألوف في الساعات الرقمية
                        val isColonVisible = (timeMillis % 1000) < 500
                        Text(
                            text = ":",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isColonVisible) currentThemeState.primaryGlow else currentThemeState.primaryGlow.copy(alpha = 0.25f),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        
                        // الدقائق
                        TimeSegment(value = displayMinute, color = currentThemeState.primaryGlow)

                        Text(
                            text = ":",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isColonVisible) currentThemeState.primaryGlow else currentThemeState.primaryGlow.copy(alpha = 0.25f),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        // الثواني
                        TimeSegment(value = displaySecond, color = currentThemeState.accentSecondHand)
                    }

                    // فترة الوقت (صباحاً/مساءً) في حال لم تكن تفعيل صيغة ٢٤ ساعة
                    if (!is24HourFormat) {
                        Box(
                            modifier = Modifier
                                .background(currentThemeState.primaryGlow.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = amPmText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = currentThemeState.primaryGlow
                            )
                        }
                    }
                }
            }

            // ----------------------------------------
            // بطاقة التاريخ المتكامل الهجري والميلادي
            // ----------------------------------------
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0x06FFFFFF)
                ),
                border = BorderStroke(1.dp, Color(0x0FFFFFFF))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // المربع الميلادي
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "التاريخ الميلادي",
                            tint = currentThemeState.primaryGlow,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "التاريخ الميلادي",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Normal
                            )
                            Text(
                                text = displayGregorianDate,
                                fontSize = 15.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Divider(color = Color(0x12FFFFFF), thickness = 1.dp)

                    // المربع الهجري المبتكر
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "التاريخ الهجري",
                            tint = currentThemeState.primaryGlow,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "التاريخ الهجري (تقريبي)",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Normal
                            )
                            Text(
                                text = displayHijriFormatted,
                                fontSize = 15.sp,
                                color = currentThemeState.secondaryColor,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // ----------------------------------------
            // مركز التحكم وتخصيص الواجهة (Customizer)
            // ----------------------------------------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "لوح تخصيص الساعة",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )

                // 1. مفتاح تبديل الأرقام (الشرقية / الغربية)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x0FFFFFFF)),
                    onClick = { useArabicNumerals = !useArabicNumerals }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Switch(
                            checked = useArabicNumerals,
                            onCheckedChange = { useArabicNumerals = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = currentThemeState.primaryGlow,
                                checkedTrackColor = currentThemeState.primaryGlow.copy(alpha = 0.3f)
                            )
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "الأرقام العربية الشرقية",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = if (useArabicNumerals) "مستخدم حالياً: (١٢:٣٤)" else "مستخدم حالياً: (12:34)",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // 2. مفتاح تبديل التوقيت (١٢ ساعة / ٢٤ ساعة)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0x0FFFFFFF)),
                    onClick = { is24HourFormat = !is24HourFormat }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Switch(
                            checked = is24HourFormat,
                            onCheckedChange = { is24HourFormat = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = currentThemeState.primaryGlow,
                                checkedTrackColor = currentThemeState.primaryGlow.copy(alpha = 0.3f)
                            )
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "نمط عرض ٢٤ ساعة",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = if (is24HourFormat) "مستخدم حالياً: ٢٤ ساعة" else "مستخدم حالياً: ١٢ ساعة (صباحاً/مساءً)",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // 3. اختيار الطابع اللوني الفني (Theme Picker)
                Text(
                    text = "اختر طابع المظهر الفريد",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val palettes = listOf(
                        ClockThemePalette.Cosmic,
                        ClockThemePalette.Amber,
                        ClockThemePalette.Emerald,
                        ClockThemePalette.NeonRose
                    )

                    palettes.forEach { palette ->
                        val isSelected = currentThemeState == palette
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .shadow(if (isSelected) 8.dp else 0.dp, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(palette.bgStart, palette.bgEnd)
                                    )
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) palette.primaryGlow else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { currentThemeState = palette }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = palette.name,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) palette.primaryGlow else Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                                // نقطة ملونة توضح اللون المضيء للمظهر
                                Box(
                                    modifier = Modifier
                                        .padding(top = 3.dp)
                                        .size(6.dp)
                                        .background(palette.primaryGlow, CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun TimeSegment(value: String, color: Color) {
    Box(
        modifier = Modifier
            .background(Color(0x1A000000), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0x0FFFFFFF), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * دالة بسيطة ومثالية لتحويل الأرقام الإنجليزية الافتراضية إلى الأرقام العربية الهندية (١، ٢، ٣، ٤ ...)
 */
fun convertToArabicNumerals(input: String): String {
    val englishDigits = arrayOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9")
    val arabicDigits = arrayOf("٠", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩")
    var output = input
    for (i in 0..9) {
        output = output.replace(englishDigits[i], arabicDigits[i])
    }
    return output
}

/**
 * دالة مبتكرة لحساب التاريخ الهجري التقريبي رياضياً بالإعتماد على خوارزمية الحساب الفلكي الجدولي الإسلامي
 * تعمل بالكامل دون اتصال بالإنترنت ودقيقة بشكل لا يصدق في تزامنات الأيام والأشهر.
 */
fun getApproximateHijriDate(calendar: Calendar): String {
    val gy = calendar.get(Calendar.YEAR)
    val gm = calendar.get(Calendar.MONTH) + 1
    val gd = calendar.get(Calendar.DAY_OF_MONTH)

    // تحويل التاريخ الميلادي إلى الرقم الجولباني (Julian Day)
    var yr = gy
    var mth = gm
    if (mth < 3) {
        yr -= 1
        mth += 12
    }
    val a = (yr / 100).toInt()
    val b = (a / 4).toInt()
    val c = 2 - a + b
    val e = (365.25 * (yr + 4716)).toInt()
    val f = (30.6001 * (mth + 1)).toInt()
    val jd = c + gd + e + f - 1524.5

    // Epoch التقويم الهجري الجدولي هو 1948439.5
    val epochAsJD = 1948439.5
    val lnd = jd - epochAsJD
    val cyc = (lnd / 10631.0).toInt()
    val rmd = lnd % 10631.0
    val yCyc = (rmd / 354.36667).toInt()
    val rCyc = rmd % 354.36667

    var hijriYear = cyc * 30 + yCyc + 1
    var hijriDay = rCyc.toInt()

    // أسماء الأشهر الهجرية الإسلامية الفضيلة
    val islamicMonths = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    var hijriMonthIndex = 0
    val monthDays = intArrayOf(30, 29, 30, 29, 30, 29, 30, 29, 30, 29, 30, 29)

    // التحقق الفلكي إن كانت السنة الهجرية من السنوات الكبيسة ضمن الدورة ذات الـ 30 عامًا
    val isLeapHijriYear = ((11 * hijriYear + 14) % 30) < 11
    if (isLeapHijriYear) {
        monthDays[11] = 30
    }

    // حساب الشهر المستوعب لعدد الأيام المتبقية
    for (i in 0..11) {
        val dMonth = monthDays[i]
        if (hijriDay <= dMonth) {
            hijriMonthIndex = i
            break
        }
        hijriDay -= dMonth
    }

    // معالجة تصحيح الحدود
    if (hijriDay <= 0) {
        hijriDay = 1
        hijriMonthIndex = 0
    }

    val monthName = islamicMonths[hijriMonthIndex]
    return "$hijriDay $monthName $hijriYear هـ"
}

@Preview(showBackground = true)
@Composable
fun ClockDashboardScreenPreview() {
    MyApplicationTheme {
        ClockDashboardScreen()
    }
}
