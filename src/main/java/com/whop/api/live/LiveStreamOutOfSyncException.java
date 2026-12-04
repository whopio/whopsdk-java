package com.whop.api.live;

import java.io.IOException;

/**
 * A {@code stream.patch} event did not follow the event before it, was not JSON, or could not be applied to the answer
 * the stream holds: a drop, after which the stream reconnects for a fresh snapshot. The cause, when there is one, is
 * why the patch could not be read or applied.
 */
public class LiveStreamOutOfSyncException extends IOException {
    private static final long serialVersionUID = 1L;

    public LiveStreamOutOfSyncException(String message) {
        super(message);
    }

    public LiveStreamOutOfSyncException(String message, Throwable cause) {
        super(message, cause);
    }
}
