package com.cleary.app.batch

import java.io.Serializable

/** A photo the user picked for a batch add: the name it has on the phone, and where to read it. */
data class PickedPhoto(val name: String, val uri: String) : Serializable

/**
 * The photos picked for one batch add. Pasted text refers to them by file name, e.g. `kucing.jpg`
 * (capitals don't matter, and the extension may be left out).
 */
data class PhotoPool(val photos: List<PickedPhoto> = emptyList()) {

    fun find(reference: String): PickedPhoto? {
        val ref = reference.trim().lowercase()
        if (ref.isEmpty()) return null
        photos.firstOrNull { it.name.lowercase() == ref }?.let { return it }
        // No extension typed: match on the name alone ("kucing" finds "kucing.jpg").
        if (!ref.contains('.')) return photos.firstOrNull { baseName(it.name) == ref }
        return null
    }

    private fun baseName(name: String): String =
        name.lowercase().substringBeforeLast('.', name.lowercase())

    companion object {
        val EMPTY = PhotoPool()
    }
}

/** Adds [added] to [current]; a photo with the same name (ignoring capitals) replaces the old one. */
fun mergePhotos(current: List<PickedPhoto>, added: List<PickedPhoto>): List<PickedPhoto> {
    val names = added.map { it.name.lowercase() }.toSet()
    return current.filter { it.name.lowercase() !in names } + added
}
