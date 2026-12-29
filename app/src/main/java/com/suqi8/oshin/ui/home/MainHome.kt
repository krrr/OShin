package com.suqi8.oshin.ui.home

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.suqi8.oshin.R
import com.suqi8.oshin.ui.activity.components.Card
import com.suqi8.oshin.ui.activity.components.addline
import com.suqi8.oshin.ui.main.DeviceInfo
import com.suqi8.oshin.ui.main.FridaStatus
import com.suqi8.oshin.ui.main.HomeViewModel
import com.suqi8.oshin.ui.main.ModuleStatus
import com.suqi8.oshin.ui.main.RootStatus
import com.suqi8.oshin.ui.main.Status
import com.suqi8.oshin.ui.module.SearchableItem
import com.suqi8.oshin.utils.GetFuncRoute
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.G2RoundedCornerShape
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun MainHome(
    padding: PaddingValues,
    topAppBarScrollBehavior: ScrollBehavior,
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = Modifier
        .fillMaxSize()
        .background(MiuixTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .overScrollVertical()
                .scrollEndHaptic()
                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 16.dp,
                bottom = padding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // --- 状态面板 ---
            item {
                DashboardSection(
                    moduleStatus = uiState.moduleStatus,
                    rootStatus = uiState.rootStatus,
                    fridaStatus = uiState.fridaStatus
                )
            }

            // --- 设备信息 ---
            item {
                uiState.deviceInfo?.let { DeviceInfoSection(info = it) }
            }

            // --- 随机功能 ---
            if (uiState.randomFeatures.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionTitle(titleResId = R.string.section_title_features)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            cornerRadius = 16.dp,
                            insideMargin = PaddingValues(vertical = 4.dp)
                        ) {
                            uiState.randomFeatures.forEachIndexed { index, feature ->
                                FeatureItem(
                                    feature = feature,
                                    onClick = {
                                        navController.navigate("${feature.route}?highlightKey=${feature.key}")
                                    }
                                )
                                if (index < uiState.randomFeatures.lastIndex) {
                                    addline()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 视觉组件 ---

@Composable
fun SectionTitle(titleResId: Int) {
    SmallTitle(text = stringResource(id = titleResId))
}

@Composable
fun DashboardSection(moduleStatus: ModuleStatus, rootStatus: RootStatus, fridaStatus: FridaStatus) {
    Column(
        modifier = Modifier
            .animateContentSize()
            .fillMaxWidth()
    ) {
        SectionTitle(titleResId = R.string.section_title_status)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HUDStatusModule(
                Modifier.weight(1f),
                moduleStatus.status,
                Icons.Default.VerifiedUser,
                stringResource(id = R.string.module_status),
                moduleStatus.message
            )
            HUDStatusModule(
                Modifier.weight(1f),
                rootStatus.status,
                Icons.Default.Security,
                stringResource(id = R.string.root_status),
                rootStatus.version
            )
        }
    }
}

@Composable
fun HUDStatusModule(
    modifier: Modifier = Modifier,
    status: Status,
    icon: ImageVector,
    title: String,
    message: String
) {
    val baseColor = when (status) {
        Status.SUCCESS -> Color(0xFF22C55E)
        Status.ERROR -> Color(0xFFEF4444)
        Status.WARNING -> Color(0xFFF59E0B)
        Status.LOADING -> MiuixTheme.colorScheme.primary
    }

    Card(
        modifier = modifier,
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusIndicatorRing(status = status, color = baseColor)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = MiuixTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = message,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StatusIndicatorRing(status: Status, color: Color) {
    val infiniteTransition = rememberInfiniteTransition()

    val ringAlpha by if (status == Status.LOADING) {
        infiniteTransition.animateFloat(
            0.3f,
            1f,
            infiniteRepeatable(tween(800), RepeatMode.Reverse)
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    val rotation by if (status == Status.LOADING) {
        infiniteTransition.animateFloat(
            0f,
            360f,
            infiniteRepeatable(tween(1500), RepeatMode.Restart)
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(36.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = color,
                startAngle = rotation,
                sweepAngle = if (status == Status.LOADING) 90f else 360f,
                useCenter = false,
                style = Stroke(2.dp.toPx(), cap = StrokeCap.Round),
                alpha = ringAlpha
            )
            if (status != Status.LOADING) {
                drawCircle(color.copy(alpha = 0.2f), radius = center.x * 0.7f)
            }
        }
        Icon(
            imageVector = when (status) {
                Status.SUCCESS -> Icons.Default.VerifiedUser
                Status.ERROR -> Icons.Default.BugReport
                Status.WARNING -> Icons.Default.Warning
                Status.LOADING -> Icons.Default.Security
            },
            contentDescription = "Status",
            tint = color,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun DeviceInfoSection(info: DeviceInfo) {
    Column(
        modifier = Modifier
            .animateContentSize()
            .fillMaxWidth()
    ) {
        SectionTitle(titleResId = R.string.section_title_device_info)

        HUDModuleContainer(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                Arrangement.SpaceEvenly,
                Alignment.CenterVertically
            ) {
                HUDCircularGauge(
                    value = info.batteryHealthPercent,
                    title = stringResource(id = R.string.gauge_title_health),
                    color = Color(0xFF22C55E)
                )

                val currentCapacityValue =
                    if (info.designCapacity > 0) (info.currentCapacity.toFloat() / info.designCapacity.toFloat()) * 100 else 0f
                val currentCapacityText =
                    if (info.designCapacity > 0 && info.currentCapacity > 0) "${info.currentCapacity} mAh" else "N/A"
                HUDCircularGauge(
                    value = currentCapacityValue,
                    title = stringResource(id = R.string.gauge_title_capacity),
                    color = MiuixTheme.colorScheme.primary,
                    valueText = currentCapacityText
                )

                val cycleCountMax =
                    if (info.cycleCount == 0) 100 else (ceil(info.cycleCount / 100.0).toInt() * 100)
                val cycleProgress =
                    if (cycleCountMax > 0) (info.cycleCount.toFloat() / cycleCountMax.toFloat()) * 100f else 0f
                HUDCircularGauge(
                    value = cycleProgress,
                    title = stringResource(id = R.string.gauge_title_cycles),
                    color = Color(0xFFF59E0B),
                    valueText = info.cycleCount.toString()
                )
            }
            addline()

            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TextInfoRow(
                    stringResource(id = R.string.text_info_design_capacity),
                    "${info.designCapacity} mAh"
                )
                TextInfoRow(
                    stringResource(id = R.string.text_info_actual_capacity),
                    "${info.fullCapacity} mAh"
                )
                TextInfoRow(
                    stringResource(id = R.string.text_info_calculated_health),
                    "%.1f".format(info.calculatedHealth) + "%"
                )
            }

            addline()

            FlowRow(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoChip(
                    icon = Icons.Default.Public,
                    label = stringResource(id = R.string.chip_label_region),
                    value = info.country
                )
                InfoChip(
                    icon = Icons.Default.PhoneAndroid,
                    label = stringResource(id = R.string.chip_label_android),
                    value = "${info.androidVersion} (API ${info.sdkVersion})"
                )
                InfoChip(
                    icon = Icons.Default.Layers,
                    label = stringResource(id = R.string.chip_label_system),
                    value = info.systemVersion
                )
                InfoChip(
                    icon = Icons.Default.Storage,
                    label = stringResource(id = R.string.chip_label_status),
                    value = "${info.batteryHealthDisplay} (${info.batteryHealthRaw})"
                )
            }
        }
    }
}

@Composable
fun TextInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            fontSize = 13.sp
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            color = MiuixTheme.colorScheme.onSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun HUDModuleContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(8.dp),
        content = content
    )
}

@Composable
fun HUDCircularGauge(
    value: Float,
    title: String,
    color: Color,
    strokeWidth: Dp = 6.dp,
    valueText: String? = null,
    startAnimation: Boolean = true
) {
    val safeValue = if (value.isNaN() || value.isInfinite()) 0f else value
    val animatedValue by animateFloatAsState(
        targetValue = if (startAnimation) safeValue else 0f,
        animationSpec = tween(1000, 300)
    )
    val textColor = MiuixTheme.colorScheme.onSurface

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sweepAngle = (animatedValue / 100f) * 360f
                val angleRad = (sweepAngle - 90) * (Math.PI / 180f).toFloat()

                for (i in 0..360 step 15) {
                    val tickLength = if (i % 45 == 0) 6.dp.toPx() else 3.dp.toPx()
                    val angle = i * (Math.PI / 180f).toFloat()
                    drawLine(
                        color = textColor.copy(alpha = 0.2f),
                        start = Offset(
                            center.x + (center.x - tickLength) * cos(angle),
                            center.y + (center.y - tickLength) * sin(angle)
                        ),
                        end = Offset(
                            center.x + center.x * cos(angle),
                            center.y + center.y * sin(angle)
                        ),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                drawArc(
                    color.copy(alpha = 0.2f),
                    -90f,
                    360f,
                    false,
                    style = Stroke(strokeWidth.toPx())
                )
                if (animatedValue > 0) drawArc(
                    color,
                    -90f,
                    sweepAngle,
                    false,
                    style = Stroke(strokeWidth.toPx(), cap = StrokeCap.Round)
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            color.copy(alpha = 0.8f),
                            Color.Transparent
                        )
                    ),
                    radius = strokeWidth.toPx() * 1.5f,
                    center = Offset(
                        center.x + (center.x - strokeWidth.toPx() / 2) * cos(angleRad),
                        center.y + (center.y - strokeWidth.toPx() / 2) * sin(angleRad)
                    )
                )
            }
            Text(
                valueText ?: "${animatedValue.roundToInt()}%",
                color = textColor,
                fontSize = if (valueText != null && valueText.length > 4) 12.sp else 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            title,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            fontSize = 12.sp
        )
    }
}

@Composable
fun InfoChip(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .clip(G2RoundedCornerShape(10.dp))
            .background(MiuixTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MiuixTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                fontSize = 11.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun FeatureItem(feature: SearchableItem, onClick: () -> Unit) {
    val context = LocalContext.current

    // 从 routeId 生成可读路径
    val routeId = feature.route.substringAfter("feature/")
    val summaryWithRoute = remember(feature.summary, routeId) {
        val route = GetFuncRoute(routeId, context) // 使用我们之前的路径转换函数
        (feature.summary) + if (route.isNotEmpty() && feature.summary.isNotEmpty()) "\n$route" else route
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = feature.title,
                color = MiuixTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            if (summaryWithRoute.isNotEmpty()) {
                Text(
                    text = summaryWithRoute,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
