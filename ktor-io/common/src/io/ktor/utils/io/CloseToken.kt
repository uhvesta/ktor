/*
 * Copyright 2014-2025 JetBrains s.r.o and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

package io.ktor.utils.io

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CopyableThrowable
import kotlinx.coroutines.ExperimentalCoroutinesApi

internal val CLOSED = CloseToken(null)

@OptIn(ExperimentalCoroutinesApi::class)
internal class CloseToken(private val origin: Throwable?) {

    val hasCause: Boolean get() = origin != null

    companion object {
        inline fun CloseToken.wrapCause(
            wrap: (Throwable) -> Throwable = ::ClosedByteChannelException
        ): Throwable? {
            if (origin == null) return null
            if (origin is CopyableThrowable<*>) {
                origin.createCopy()?.let { return it }
            }
            return when (origin) {
                is CancellationException -> CancellationException(origin.message, origin)
                else -> wrap(origin)
            }
        }

        inline fun CloseToken.throwOrNull(wrap: (Throwable) -> Throwable): Unit? =
            wrapCause(wrap)?.let { throw it }
    }
}
