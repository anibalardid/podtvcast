package com.podtvcast.app.data

import androidx.annotation.StringRes
import com.podtvcast.app.R
import com.podtvcast.app.data.db.PodcastEntity

object PodcastLibrary {
    @StringRes
    fun detailActionLabelRes(followed: Boolean): Int =
        if (followed) R.string.action_unfollow else R.string.action_follow

    fun nextFollowedState(currentlyFollowed: Boolean): Boolean = !currentlyFollowed

    fun preserveExistingLibraryState(
        discovered: PodcastEntity,
        existing: PodcastEntity?
    ): PodcastEntity = discovered.copy(
        followed = existing?.followed ?: false,
        addedAt = existing?.addedAt ?: discovered.addedAt
    )
}
