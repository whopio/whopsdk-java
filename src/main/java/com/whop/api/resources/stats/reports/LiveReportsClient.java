package com.whop.api.resources.stats.reports;

import com.whop.api.core.ClientOptions;
import com.whop.api.core.RequestOptions;
import com.whop.api.live.Live;
import com.whop.api.live.LiveOptions;
import com.whop.api.live.LiveStream;
import com.whop.api.resources.stats.reports.requests.BuildReportsRequest;
import com.whop.api.resources.stats.reports.types.BuildReportsResponse;
import java.time.Duration;
import java.util.function.Predicate;

/**
 * {@link ReportsClient} with its live reads: each one's answer now and every time it changes.
 */
public class LiveReportsClient extends ReportsClient {
    public LiveReportsClient(ClientOptions clientOptions) {
        super(clientOptions);
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(BuildReportsRequest request) {
        return watchBuild(request, LiveOptions.defaults());
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(BuildReportsRequest request, LiveOptions options) {
        return Live.watch(clientOptions, through -> new ReportsClient(through).build(request), options);
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            BuildReportsRequest request,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout) {
        return waitForBuild(request, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            BuildReportsRequest request,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions, through -> new ReportsClient(through).build(request), until, failWhen, timeout, options);
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(BuildReportsRequest request, RequestOptions requestOptions) {
        return watchBuild(request, requestOptions, LiveOptions.defaults());
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(
            BuildReportsRequest request, RequestOptions requestOptions, LiveOptions options) {
        return Live.watch(clientOptions, through -> new ReportsClient(through).build(request, requestOptions), options);
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            BuildReportsRequest request,
            RequestOptions requestOptions,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout) {
        return waitForBuild(request, requestOptions, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            BuildReportsRequest request,
            RequestOptions requestOptions,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions,
                through -> new ReportsClient(through).build(request, requestOptions),
                until,
                failWhen,
                timeout,
                options);
    }
}
