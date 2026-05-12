package com.example.labprojectmad.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.labprojectmad.ui.GoalViewModel
import com.example.labprojectmad.ui.theme.*

@Composable
fun SummaryScreen(viewModel: GoalViewModel = viewModel()) {
    val totalGoals by viewModel.totalGoals.observeAsState(0)
    val completedGoals by viewModel.completedGoals.observeAsState(0)
    val distribution by viewModel.categoryDistribution.observeAsState(emptyList())
    val monthlyTrends by viewModel.monthlyTrends.observeAsState(emptyMap())
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MainGradient)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(top = 56.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Analytics",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = "Visualization of your growth",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                    
                    IconButton(
                        onClick = { viewModel.shareSummary(context) },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(GlassWhite)
                            .border(1.dp, GlassBorder, CircleShape)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    }
                }
            }

            item {
                DashboardHeader(total = totalGoals, completed = completedGoals)
            }

            item {
                SectionTitle("Monthly Activity")
                MonthlyTrendsCard(monthlyTrends)
            }

            item {
                SectionTitle("Category Breakdown")
                CategoryAnalyticsCard(distribution)
            }
            
            item {
                SectionTitle("Summary Stats")
                DetailStatsRow(totalGoals, completedGoals)
            }

            item {
                AestheticFooter()
            }
        }
    }
}

@Composable
fun AestheticFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(
            modifier = Modifier
                .width(40.dp)
                .clip(CircleShape),
            thickness = 4.dp,
            color = Color.White.copy(alpha = 0.1f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "GOAL TRACKER PRO",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.3f),
            letterSpacing = 2.sp
        )
        Text(
            text = "Version 1.2.0",
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
fun CategoryAnalyticsCard(distribution: List<com.example.labprojectmad.data.CategoryCount>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(32.dp)),
        color = GlassWhite
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            if (distribution.isEmpty()) {
                Text("No data yet. Start tracking!", color = Color.White.copy(alpha = 0.5f))
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Donut Chart
                    Box(modifier = Modifier.size(140.dp), contentAlignment = Alignment.Center) {
                        val total = distribution.sumOf { it.count }.toFloat()
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            var startAngle = -90f
                            distribution.forEach { item ->
                                val sweepAngle = (item.count / total) * 360f
                                drawArc(
                                    color = getCategoryColor(item.category),
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = false,
                                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                                )
                                startAngle += sweepAngle
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = total.toInt().toString(), fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text(text = "Goals", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                    }

                    // Legend
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        distribution.forEach { item ->
                            LegendItem(item.category, item.count, getCategoryColor(item.category))
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Detailed Bars
                val maxCount = (distribution.maxOfOrNull { it.count } ?: 1).toFloat()
                distribution.forEach { item ->
                    CategoryBar(item.category, item.count, maxCount)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun LegendItem(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(text = count.toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MonthlyTrendsCard(trends: Map<String, Int>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(32.dp)),
        color = GlassWhite
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            if (trends.isEmpty()) {
                Text("Not enough data for trends", color = Color.White.copy(alpha = 0.5f))
            } else {
                val maxVal = (trends.values.maxOrNull()?.coerceAtLeast(1) ?: 1).toFloat()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .padding(top = 16.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val spacing = width / (trends.size - 1).coerceAtLeast(1)
                        
                        // Draw horizontal grid lines
                        val gridLines = 4
                        for (i in 0..gridLines) {
                            val y = height * (i.toFloat() / gridLines)
                            drawLine(
                                color = Color.White.copy(alpha = 0.05f),
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        val path = Path()
                        trends.values.forEachIndexed { index, value ->
                            val x = index * spacing
                            val y = height - (value / maxVal * height)
                            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        
                        drawPath(
                            path = path,
                            color = Secondary,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                        
                        // Points
                        trends.values.forEachIndexed { index, value ->
                            val x = index * spacing
                            val y = height - (value / maxVal * height)
                            drawCircle(color = Color.White, radius = 5.dp.toPx(), center = Offset(x, y))
                            drawCircle(color = Secondary, radius = 3.dp.toPx(), center = Offset(x, y))
                        }
                    }
                }
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    trends.keys.forEach { month ->
                        Text(text = month, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryBar(label: String, count: Int, max: Float) {
    val barWidth = if (max > 0) count / max else 0f
    val color = getCategoryColor(label)

    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = "$count", color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            val animatedWidth by animateFloatAsState(targetValue = barWidth, animationSpec = tween(1000), label = "bar")
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun DetailStatsRow(total: Int, completed: Int) {
    val active = (total - completed).coerceAtLeast(0)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DetailStatCard(
            modifier = Modifier.weight(1f),
            label = "Active Goals",
            value = active.toString(),
            color = AppCyan
        )
        DetailStatCard(
            modifier = Modifier.weight(1f),
            label = "Completed",
            value = completed.toString(),
            color = FitnessColor
        )
    }
}

@Composable
fun DetailStatCard(modifier: Modifier, label: String, value: String, color: Color) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(24.dp)),
        color = GlassWhite
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = label, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            Text(text = value, color = color, fontSize = 32.sp, fontWeight = FontWeight.Black)
        }
    }
}
