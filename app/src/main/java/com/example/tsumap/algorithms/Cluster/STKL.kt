package com.example.tsumap.algorithms.Cluster


import android.graphics.Color
import android.graphics.Point
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color.Companion.Red
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun ColorClusters(){
    val Points = listOf(Point(125, 80),Point(95, 123),Point(120, 87), Point(240, 111),Point(210, 169),Point(130, 37),Point(270, 108),Point(250, 60),Point(130, 75),Point(130, 101))
    val Clusters = StartKlasterising(Points)
    for (i in 0 until Clusters.count())
    {
        for (j in 0 until Clusters[i].Points.count())
        {
            Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Red,
                radius = 4f,
                center = Offset(Clusters[i].Points[j].x.toFloat(), Clusters[i].Points[j].y.toFloat()),
                style = Stroke(width = 5f),
                alpha = 0.5f
            )
        }
        }
    }
}


