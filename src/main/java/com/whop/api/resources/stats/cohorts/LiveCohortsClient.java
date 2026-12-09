package com.whop.api.resources.stats.cohorts;

import com.whop.api.core.ClientOptions;
import com.whop.api.core.RequestOptions;
import com.whop.api.live.Live;
import com.whop.api.live.LiveOptions;
import com.whop.api.live.LiveStream;
import com.whop.api.resources.stats.cohorts.requests.BuildCohortsRequest;
import com.whop.api.resources.stats.cohorts.types.BuildCohortsResponse;
import java.time.Duration;
import java.util.function.Predicate;

/**
 * {@link CohortsClient} with its live reads: each one's answer now and every time it changes.
 */
public class LiveCohortsClient extends CohortsClient {
    public LiveCohortsClient(ClientOptions clientOptions) {
        super(clientOptions);
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildCohortsResponse> watchBuild(String metric, BuildCohortsRequest request) {
        return watchBuild(metric, request, LiveOptions.defaults());
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildCohortsResponse> watchBuild(
            String metric, BuildCohortsRequest request, LiveOptions options) {
        return Live.watch(clientOptions, through -> new CohortsClient(through).build(metric, request), options);
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildCohortsResponse waitForBuild(
            String metric,
            BuildCohortsRequest request,
            Predicate<? super BuildCohortsResponse> until,
            Predicate<? super BuildCohortsResponse> failWhen,
            Duration timeout) {
        return waitForBuild(metric, request, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildCohortsResponse waitForBuild(
            String metric,
            BuildCohortsRequest request,
            Predicate<? super BuildCohortsResponse> until,
            Predicate<? super BuildCohortsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions,
                through -> new CohortsClient(through).build(metric, request),
                until,
                failWhen,
                timeout,
                options);
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildCohortsResponse> watchBuild(
            String metric, BuildCohortsRequest request, RequestOptions requestOptions) {
        return watchBuild(metric, request, requestOptions, LiveOptions.defaults());
    }

    /** {@code build}'s answer now and each time it changes; see {@link LiveStream}. */
    public LiveStream<BuildCohortsResponse> watchBuild(
            String metric, BuildCohortsRequest request, RequestOptions requestOptions, LiveOptions options) {
        return Live.watch(
                clientOptions, through -> new CohortsClient(through).build(metric, request, requestOptions), options);
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildCohortsResponse waitForBuild(
            String metric,
            BuildCohortsRequest request,
            RequestOptions requestOptions,
            Predicate<? super BuildCohortsResponse> until,
            Predicate<? super BuildCohortsResponse> failWhen,
            Duration timeout) {
        return waitForBuild(metric, request, requestOptions, until, failWhen, timeout, LiveOptions.defaults());
    }

    /**
     * The first of {@code build}'s answers that {@code until} accepts, the current one included. {@code
     * failWhen} is checked first, and a null {@code timeout} waits indefinitely; see {@link Live#waitFor}.
     */
    public BuildCohortsResponse waitForBuild(
            String metric,
            BuildCohortsRequest request,
            RequestOptions requestOptions,
            Predicate<? super BuildCohortsResponse> until,
            Predicate<? super BuildCohortsResponse> failWhen,
            Duration timeout,
            LiveOptions options) {
        return Live.waitFor(
                clientOptions,
                through -> new CohortsClient(through).build(metric, request, requestOptions),
                until,
                failWhen,
                timeout,
                options);
    }
}
