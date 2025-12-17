package com.ssafy.ssafyfinalproject.util

import com.ssafy.ssafyfinalproject.R

enum class Tier {
    IRON, BRONZE, SILVER, GOLD, PLATINUM,
    EMERALD, DIAMOND, MASTER, GRANDMASTER, CHALLENGER
}

data class UserRank(val tier: Tier, val division: Int)

object RankCalculator {

    fun calculate(spent: Long): UserRank = when {
        // 5만원 아래
        spent < 50_000L ->
            UserRank(Tier.IRON, div(spent, 0L, 50_000L))
        
        // 5 ~ 15 만원 아래
        spent < 150_000L ->
            UserRank(Tier.BRONZE, div(spent, 50_000L, 150_000L))
        
        // 15 ~ 40 만원 아래
        spent < 400_000L ->
            UserRank(Tier.SILVER, div(spent, 150_000L, 400_000L))
        
        // 40 ~ 100 만원 아래
        spent < 1_000_000L ->
            UserRank(Tier.GOLD, div(spent, 400_000L, 1_000_000L))
        
        // 100 ~ 200 만원 아래
        spent < 2_500_000L ->
            UserRank(Tier.PLATINUM, div(spent, 1_000_000L, 2_500_000L))
        
        // 200 ~ 500 만원 아래
        spent < 5_000_000L ->
            UserRank(Tier.EMERALD, div(spent, 2_500_000L, 5_000_000L))
        
        // 500 ~ 1000 만원 아래
        spent < 10_000_000L ->
            UserRank(Tier.DIAMOND, div(spent, 5_000_000L, 10_000_000L))
        
        // 1000 ~ 2000 만원 아래
        spent < 20_000_000L ->
            UserRank(Tier.MASTER, div(spent, 10_000_000L, 20_000_000L))
        
        // 2000 ~ 5000 만원 아래
        spent < 50_000_000L ->
            UserRank(Tier.GRANDMASTER, div(spent, 20_000_000L, 50_000_000L))

        // 0원일 경우
        else ->
            UserRank(Tier.CHALLENGER, 0)
    }

    private fun div(value: Long, min: Long, max: Long): Int {
        val step = (max - min) / 5
        return when {
            value < min + step -> 5
            value < min + step * 2 -> 4
            value < min + step * 3 -> 3
            value < min + step * 4 -> 2
            else -> 1
        }
    }
}

object RankIconMapper {

    // Tier 받는 형태
    fun iconRes(tier: Tier): Int = when (tier) {
        Tier.IRON -> R.drawable.rank_iron
        Tier.BRONZE -> R.drawable.rank_bronze
        Tier.SILVER -> R.drawable.rank_silver
        Tier.GOLD -> R.drawable.rank_gold
        Tier.PLATINUM -> R.drawable.rank_platinum
        Tier.EMERALD -> R.drawable.rank_emerald
        Tier.DIAMOND -> R.drawable.rank_diamond
        Tier.MASTER -> R.drawable.rank_master
//        Tier.GRANDMASTER -> R.drawable.rank_grandmaster
//        Tier.CHALLENGER -> R.drawable.rank_challenger
        Tier.GRANDMASTER -> TODO()
        Tier.CHALLENGER -> TODO()
    }

    // UserRank 받는 형태
    fun iconRes(rank: UserRank): Int = iconRes(rank.tier)
}