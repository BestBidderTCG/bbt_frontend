package com.gps_g6.bestbiddertcg.feature.profile.presentation.components

import androidx.annotation.DrawableRes
import com.gps_g6.bestbiddertcg.R

object AvatarResources {

    const val DEFAULT_AVATAR = 1

    @DrawableRes
    fun getDrawable(avatarNum: Int?): Int {
        return when (avatarNum) {
            1 -> R.drawable.avatar_01_angry_sprigatito
            2 -> R.drawable.avatar_02_dizzy_piplup
            3 -> R.drawable.avatar_03_happy_cubchoo
            4 -> R.drawable.avatar_04_happy_eevee
            5 -> R.drawable.avatar_05_teemo
            6 -> R.drawable.avatar_06_thresh
            7 -> R.drawable.avatar_07_yuumi
            8 -> R.drawable.avatar_08_poro
            9 -> R.drawable.avatar_09_happy_sylveon
            10 -> R.drawable.avatar_10_pain_mimikyu
            11 -> R.drawable.avatar_11_sigh_snivy
            12 -> R.drawable.avatar_12_worried_minun
            else -> R.drawable.avatar_01_angry_sprigatito
        }
    }
}
