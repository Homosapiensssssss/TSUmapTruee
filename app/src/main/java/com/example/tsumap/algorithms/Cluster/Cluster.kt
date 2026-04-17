package com.example.tsumap.algorithms.Cluster


import android.content.ContentValues.TAG
import android.graphics.Point
import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.sqrt

fun StartKlasterising(points: List<Point>): List<Cluster> {
    if (points.size < 2) return listOf(Cluster(points.firstOrNull() ?: Point(0,0), points))

    val maxK = (points.size - 1).coerceAtMost(10)
    val minK = 2

    return FindBestK(points, minK, maxK)
}

fun FindBestK(Stars: List<Point>, MinK: Int = 2, MaxK: Int = 10): List<Cluster> {
    var BestK = MinK
    var BestClusters: List<Cluster> = listOf()
    var WcssList = mutableListOf<Double>()


    for (k in MinK..MaxK) {
        var KList = InitCentroids(Stars, k)
        var Clusters = Klaster(KList, Stars)
        var Wcss = WCSS(Clusters)
        WcssList.add(Wcss)
    }

    var BestElbow = 0.0
    for (i in 1 until WcssList.count() - 1) {
        var Diff1 = WcssList[i - 1] - WcssList[i]
        var Diff2 = WcssList[i] - WcssList[i + 1]
        var Elbow = Diff1 - Diff2

        if (Elbow > BestElbow) {
            BestElbow = Elbow
            BestK = MinK + i
        }
    }

    var FinalKList = InitCentroids(Stars, BestK)
    BestClusters = Klaster(FinalKList, Stars)

    return BestClusters
}
fun InitCentroids(Stars: List<Point>, K: Int): MutableList<Point> {
    var Retu = mutableListOf<Point>()
    var Step = Stars.count() / K

    for (i in 0 until K) {
        var Index = i * Step
        if (Index >= Stars.count()) Index = Stars.count() - 1
        Retu.add(Stars[Index])
    }
    return Retu
}
fun Klaster(
    KList: MutableList<Point>,
    Stars: List<Point>,
    iteration: Int = 0,
    PreviousWcss: Double = Double.MAX_VALUE
): List<Cluster> {
    val Assignments = Closer(KList, Stars)
    val Points = Stars(Assignments, KList)
    var Clusters = mutableListOf<Cluster>()
    for (i in 0 until KList.count()) {
        Clusters.add(Cluster(KList[i], Points[i]))
    }
    var CurrentWcss = WCSS(Clusters)
    var Diff = PreviousWcss - CurrentWcss
    if (iteration >= 100 || Diff < 0.0001) {
        return Clusters
    }
    Center(Assignments, KList)
    return Klaster(KList, Stars, iteration + 1, CurrentWcss)
}

fun Closer(KList: List<Point>, Stars: List<Point>): List<List<Point>> {
    var Retu: MutableList<List<Point>> = mutableListOf()
    for (i in 0 until Stars.count()) {
        var MinDist = Double.MAX_VALUE
        var ClosestIndex = 0
        for (j in 0 until KList.count()) {
            var dx = (KList[j].x - Stars[i].x).toDouble()
            var dy = (KList[j].y - Stars[i].y).toDouble()
            var d = sqrt(dx * dx + dy * dy)
            if (d < MinDist) {
                MinDist = d
                ClosestIndex = j
            }
        }
        Retu.add(listOf(Stars[i], KList[ClosestIndex]))
    }
    return Retu
}

fun Center(Base: List<List<Point>>, KList: MutableList<Point>): List<Point> {
    for (j in 0 until KList.count()) {
        var CountX = 0.0
        var CountY = 0.0
        var C = 0
        for (i in 0 until Base.count()) {
            if (Base[i][1] == KList[j]) {
                CountX += Base[i][0].x
                CountY += Base[i][0].y
                C++
            }
        }
        if (C > 0) {
            KList[j] = Point((CountX / C).toInt(), (CountY / C).toInt())
        }
    }
    return KList
}

fun Stars(Base: List<List<Point>>, KList: List<Point>): List<List<Point>> {
    var Retu: MutableList<List<Point>> = mutableListOf()

    for (j in 0 until KList.count()) {
        var JustList = mutableListOf<Point>()
        for (i in 0 until Base.count()) {
            if (Base[i][1] == KList[j]) {
                JustList.add(Base[i][0])
            }
        }
        Retu.add(JustList)
    }
    return Retu
}

fun WCSS(Clusters: List<Cluster>): Double {
    var Sum = 0.0

    for (i in 0 until Clusters.count()) {
        for (j in 0 until Clusters[i].Points.count()) {
            var dx = (Clusters[i].Centroid.x - Clusters[i].Points[j].x).toDouble()
            var dy = (Clusters[i].Centroid.y - Clusters[i].Points[j].y).toDouble()
            Sum += (dx * dx + dy * dy)
        }
    }
    return Sum
}

data class Cluster(
    val Centroid: Point,
    val Points: List<Point>
)