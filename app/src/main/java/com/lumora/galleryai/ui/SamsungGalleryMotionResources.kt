package com.lumora.galleryai.ui

import android.content.Context
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import com.lumora.galleryai.R

/** Reusable loaders for the compatible Samsung Gallery animation resources bundled in LUMORA. */
object SamsungGalleryMotionResources {
    fun viewerCloseEnter(context: Context): Animation = AnimationUtils.loadAnimation(context, R.anim.sgr_viewer_close_enter)
    fun viewerOpenExit(context: Context): Animation = AnimationUtils.loadAnimation(context, R.anim.sgr_viewer_open_exit)
    fun storyItemEnter(context: Context): Animation = AnimationUtils.loadAnimation(context, R.anim.sgr_story_layout_anim_scroll_up)
    fun popupMenuEnter(context: Context): Animation = AnimationUtils.loadAnimation(context, R.anim.sgr_popup_menu_show_anim)
    fun popupMenuExit(context: Context): Animation = AnimationUtils.loadAnimation(context, R.anim.sgr_popup_menu_hide_anim)
}