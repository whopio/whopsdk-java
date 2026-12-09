package com.whop.api.resources.stats.reports;

import com.whop.api.core.ClientOptions;
import com.whop.api.core.RequestOptions;
import com.whop.api.live.Live;
import com.whop.api.live.LiveOptions;
import com.whop.api.live.LiveStream;
import com.whop.api.resources.stats.reports.requests.BuildReportsRequest;
import com.whop.api.resources.stats.reports.requests.PlatformTrendsReportsRequest;
import com.whop.api.resources.stats.reports.types.BuildReportsResponse;
import com.whop.api.resources.stats.reports.types.PlatformTrendsReportsResponse;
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
    public LiveStream<BuildReportsResponse> watchBuild(String metric) {
        return watchBuild(metric, LiveOptions.defaults());
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(String metric, LiveOptions options) {
        return Live.watch(clientOptions, through -> new ReportsClient(through).build(metric), options);
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            String metric,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout) {
        return waitForBuild(metric, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            String metric,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions, through -> new ReportsClient(through).build(metric), until, failWhen, timeout, options);
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(String metric, RequestOptions requestOptions) {
        return watchBuild(metric, requestOptions, LiveOptions.defaults());
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(
            String metric, RequestOptions requestOptions, LiveOptions options) {
        return Live.watch(clientOptions, through -> new ReportsClient(through).build(metric, requestOptions), options);
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            String metric,
            RequestOptions requestOptions,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout) {
        return waitForBuild(metric, requestOptions, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            String metric,
            RequestOptions requestOptions,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions,
                through -> new ReportsClient(through).build(metric, requestOptions),
                until,
                failWhen,
                timeout,
                options);
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(String metric, BuildReportsRequest request) {
        return watchBuild(metric, request, LiveOptions.defaults());
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(
            String metric, BuildReportsRequest request, LiveOptions options) {
        return Live.watch(clientOptions, through -> new ReportsClient(through).build(metric, request), options);
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            String metric,
            BuildReportsRequest request,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout) {
        return waitForBuild(metric, request, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            String metric,
            BuildReportsRequest request,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions,
                through -> new ReportsClient(through).build(metric, request),
                until,
                failWhen,
                timeout,
                options);
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(
            String metric, BuildReportsRequest request, RequestOptions requestOptions) {
        return watchBuild(metric, request, requestOptions, LiveOptions.defaults());
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildReportsResponse> watchBuild(
            String metric, BuildReportsRequest request, RequestOptions requestOptions, LiveOptions options) {
        return Live.watch(
                clientOptions, through -> new ReportsClient(through).build(metric, request, requestOptions), options);
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            String metric,
            BuildReportsRequest request,
            RequestOptions requestOptions,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout) {
        return waitForBuild(metric, request, requestOptions, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildReportsResponse waitForBuild(
            String metric,
            BuildReportsRequest request,
            RequestOptions requestOptions,
            Predicate<? super BuildReportsResponse> until,
            Predicate<? super BuildReportsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions,
                through -> new ReportsClient(through).build(metric, request, requestOptions),
                until,
                failWhen,
                timeout,
                options);
    }

    /** {@code platformTrends}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<PlatformTrendsReportsResponse> watchPlatformTrends() {
        return watchPlatformTrends(LiveOptions.defaults());
    }

    /** {@code platformTrends}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<PlatformTrendsReportsResponse> watchPlatformTrends(LiveOptions options) {
        return Live.watch(clientOptions, through -> new ReportsClient(through).platformTrends(), options);
    }

    /**
     * The first of {@code platformTrends}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public PlatformTrendsReportsResponse waitForPlatformTrends(
            Predicate<? super PlatformTrendsReportsResponse> until,
            Predicate<? super PlatformTrendsReportsResponse> failWhen,
            Duration timeout) {
        return waitForPlatformTrends(until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code platformTrends}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public PlatformTrendsReportsResponse waitForPlatformTrends(
            Predicate<? super PlatformTrendsReportsResponse> until,
            Predicate<? super PlatformTrendsReportsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions,
                through -> new ReportsClient(through).platformTrends(),
                until,
                failWhen,
                timeout,
                options);
    }

    /** {@code platformTrends}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<PlatformTrendsReportsResponse> watchPlatformTrends(RequestOptions requestOptions) {
        return watchPlatformTrends(requestOptions, LiveOptions.defaults());
    }

    /** {@code platformTrends}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<PlatformTrendsReportsResponse> watchPlatformTrends(
            RequestOptions requestOptions, LiveOptions options) {
        return Live.watch(clientOptions, through -> new ReportsClient(through).platformTrends(requestOptions), options);
    }

    /**
     * The first of {@code platformTrends}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public PlatformTrendsReportsResponse waitForPlatformTrends(
            RequestOptions requestOptions,
            Predicate<? super PlatformTrendsReportsResponse> until,
            Predicate<? super PlatformTrendsReportsResponse> failWhen,
            Duration timeout) {
        return waitForPlatformTrends(requestOptions, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code platformTrends}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public PlatformTrendsReportsResponse waitForPlatformTrends(
            RequestOptions requestOptions,
            Predicate<? super PlatformTrendsReportsResponse> until,
            Predicate<? super PlatformTrendsReportsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions,
                through -> new ReportsClient(through).platformTrends(requestOptions),
                until,
                failWhen,
                timeout,
                options);
    }

    /** {@code platformTrends}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<PlatformTrendsReportsResponse> watchPlatformTrends(PlatformTrendsReportsRequest request) {
        return watchPlatformTrends(request, LiveOptions.defaults());
    }

    /** {@code platformTrends}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<PlatformTrendsReportsResponse> watchPlatformTrends(
            PlatformTrendsReportsRequest request, LiveOptions options) {
        return Live.watch(clientOptions, through -> new ReportsClient(through).platformTrends(request), options);
    }

    /**
     * The first of {@code platformTrends}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public PlatformTrendsReportsResponse waitForPlatformTrends(
            PlatformTrendsReportsRequest request,
            Predicate<? super PlatformTrendsReportsResponse> until,
            Predicate<? super PlatformTrendsReportsResponse> failWhen,
            Duration timeout) {
        return waitForPlatformTrends(request, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code platformTrends}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public PlatformTrendsReportsResponse waitForPlatformTrends(
            PlatformTrendsReportsRequest request,
            Predicate<? super PlatformTrendsReportsResponse> until,
            Predicate<? super PlatformTrendsReportsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions,
                through -> new ReportsClient(through).platformTrends(request),
                until,
                failWhen,
                timeout,
                options);
    }

    /** {@code platformTrends}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<PlatformTrendsReportsResponse> watchPlatformTrends(
            PlatformTrendsReportsRequest request, RequestOptions requestOptions) {
        return watchPlatformTrends(request, requestOptions, LiveOptions.defaults());
    }

    /** {@code platformTrends}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<PlatformTrendsReportsResponse> watchPlatformTrends(
            PlatformTrendsReportsRequest request, RequestOptions requestOptions, LiveOptions options) {
        return Live.watch(
                clientOptions, through -> new ReportsClient(through).platformTrends(request, requestOptions), options);
    }

    /**
     * The first of {@code platformTrends}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public PlatformTrendsReportsResponse waitForPlatformTrends(
            PlatformTrendsReportsRequest request,
            RequestOptions requestOptions,
            Predicate<? super PlatformTrendsReportsResponse> until,
            Predicate<? super PlatformTrendsReportsResponse> failWhen,
            Duration timeout) {
        return waitForPlatformTrends(request, requestOptions, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code platformTrends}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public PlatformTrendsReportsResponse waitForPlatformTrends(
            PlatformTrendsReportsRequest request,
            RequestOptions requestOptions,
            Predicate<? super PlatformTrendsReportsResponse> until,
            Predicate<? super PlatformTrendsReportsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions,
                through -> new ReportsClient(through).platformTrends(request, requestOptions),
                until,
                failWhen,
                timeout,
                options);
    }
}
