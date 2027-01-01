package com.gregmking.modemade.design.nothing

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import com.gregmking.modemade.design.api.UiSymbol

/**
 * Thin-stroke, neutral Lucide icons adapted to Android vectors; source and license in
 * design-nothing/ICONS.md. Selected navigation destinations use their own surrounding
 * selected-state control, not a duplicate filled glyph. Media controls stay chronological
 * in RTL; only directional navigation arrows mirror.
 */
@Composable
internal fun NothingSymbol(
    symbol: UiSymbol,
    description: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = LocalNothingInk.current,
) {
    val resource = when (symbol) {
        UiSymbol.Albums, UiSymbol.AlbumsSelected -> R.drawable.modemade_n_disc_3
        UiSymbol.Artists, UiSymbol.ArtistsSelected -> R.drawable.modemade_n_user_round
        UiSymbol.Songs, UiSymbol.SongsSelected -> R.drawable.modemade_n_audio_waveform
        UiSymbol.Playlists, UiSymbol.PlaylistsSelected -> R.drawable.modemade_n_list_music
        UiSymbol.Podcast, UiSymbol.Mic -> R.drawable.modemade_n_mic
        UiSymbol.Shows, UiSymbol.ShowsSelected -> R.drawable.modemade_n_layout_grid
        UiSymbol.New, UiSymbol.NewSelected -> R.drawable.modemade_n_inbox
        UiSymbol.History, UiSymbol.HistorySelected -> R.drawable.modemade_n_clock
        UiSymbol.Search -> R.drawable.modemade_n_search
        UiSymbol.Settings -> R.drawable.modemade_n_settings
        UiSymbol.Palette -> R.drawable.modemade_n_palette
        UiSymbol.Back -> R.drawable.modemade_n_arrow_left
        UiSymbol.ChevronRight -> R.drawable.modemade_n_chevron_right
        UiSymbol.More -> R.drawable.modemade_n_ellipsis_vertical
        UiSymbol.Grid -> R.drawable.modemade_n_layout_grid
        UiSymbol.List -> R.drawable.modemade_n_list
        UiSymbol.Play -> R.drawable.modemade_n_play
        UiSymbol.Pause -> R.drawable.modemade_n_pause
        UiSymbol.Shuffle -> R.drawable.modemade_n_shuffle
        UiSymbol.Previous -> R.drawable.modemade_n_skip_back
        UiSymbol.Next -> R.drawable.modemade_n_skip_forward
        UiSymbol.Like -> R.drawable.modemade_n_heart
        UiSymbol.LikeFilled -> R.drawable.modemade_n_heart_filled
        UiSymbol.Repeat -> R.drawable.modemade_n_repeat
        UiSymbol.RepeatOne -> R.drawable.modemade_n_repeat_1
        UiSymbol.Queue, UiSymbol.UpNext -> R.drawable.modemade_n_list_ordered
        UiSymbol.Output -> R.drawable.modemade_n_speaker
        UiSymbol.Timer -> R.drawable.modemade_n_moon_star
        UiSymbol.Down -> R.drawable.modemade_n_chevron_down
        UiSymbol.Lyrics, UiSymbol.Transcript -> R.drawable.modemade_n_text_quote
        UiSymbol.Download -> R.drawable.modemade_n_download
        UiSymbol.Downloaded -> R.drawable.modemade_n_circle_check
        UiSymbol.Bookmark -> R.drawable.modemade_n_bookmark
        UiSymbol.BookmarkFilled -> R.drawable.modemade_n_bookmark_filled
        UiSymbol.Chapters -> R.drawable.modemade_n_list_tree
        UiSymbol.Info -> R.drawable.modemade_n_info
        UiSymbol.Check -> R.drawable.modemade_n_check
        UiSymbol.Close -> R.drawable.modemade_n_x
        UiSymbol.SkipBack -> R.drawable.modemade_n_rotate_ccw
        UiSymbol.SkipForward -> R.drawable.modemade_n_rotate_cw
        UiSymbol.Volume -> R.drawable.modemade_n_volume_2
        UiSymbol.Sort -> R.drawable.modemade_n_arrow_down_wide_narrow
        UiSymbol.Add -> R.drawable.modemade_n_plus
        UiSymbol.Headphones -> R.drawable.modemade_n_headphones
        UiSymbol.Folder -> R.drawable.modemade_n_folder
        UiSymbol.Video -> R.drawable.modemade_n_video
        UiSymbol.Cast -> R.drawable.modemade_n_cast
        UiSymbol.PlaylistsAdd -> R.drawable.modemade_n_list_plus
        UiSymbol.Equalizer -> R.drawable.modemade_n_audio_lines
        UiSymbol.Remove -> R.drawable.modemade_n_minus
        UiSymbol.Muted -> R.drawable.modemade_n_muted
        UiSymbol.Share -> R.drawable.modemade_n_share
        UiSymbol.Delete -> R.drawable.modemade_n_delete
        UiSymbol.OpenLink -> R.drawable.modemade_n_open_link
        UiSymbol.QueueRemove -> R.drawable.modemade_n_list_remove
        UiSymbol.DragHandle -> R.drawable.modemade_n_drag
        UiSymbol.Refresh -> R.drawable.modemade_n_refresh
        UiSymbol.Fullscreen -> R.drawable.modemade_n_fullscreen
        UiSymbol.FullscreenExit -> R.drawable.modemade_n_fullscreen_exit
        UiSymbol.Copy -> R.drawable.modemade_n_copy
        UiSymbol.Key -> R.drawable.modemade_n_key
        UiSymbol.Shield -> R.drawable.modemade_n_shield
        UiSymbol.Keyboard -> R.drawable.modemade_n_keyboard
        UiSymbol.Undo -> R.drawable.modemade_n_undo
        UiSymbol.Edit -> R.drawable.modemade_n_edit
        UiSymbol.Link -> R.drawable.modemade_n_link
        UiSymbol.Send -> R.drawable.modemade_n_arrow_up
        UiSymbol.Photo -> R.drawable.modemade_n_image
        UiSymbol.File -> R.drawable.modemade_n_file_text
        UiSymbol.Screen -> R.drawable.modemade_n_smartphone
        UiSymbol.Sites -> R.drawable.modemade_n_globe
        UiSymbol.Archive -> R.drawable.modemade_n_archive
        UiSymbol.MarkAllRead -> R.drawable.modemade_n_check_check
        UiSymbol.TextSettings -> R.drawable.modemade_n_case_sensitive
        UiSymbol.Notify -> R.drawable.modemade_n_bell
    }
    Image(
        painter = painterResource(resource),
        contentDescription = description,
        modifier = modifier,
        colorFilter = ColorFilter.tint(tint),
    )
}
