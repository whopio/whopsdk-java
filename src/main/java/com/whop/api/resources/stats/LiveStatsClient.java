package com.whop.api.resources.stats;

import com.whop.api.core.ClientOptions;
import com.whop.api.core.Suppliers;
import com.whop.api.resources.stats.cohorts.LiveCohortsClient;
import com.whop.api.resources.stats.reports.LiveReportsClient;
import com.whop.api.resources.stats.timeseries.LiveTimeSeriesClient;
import java.util.function.Supplier;

/**
 * {@link StatsClient} with the live reads under it.
 */
public class LiveStatsClient extends StatsClient {
    private final Supplier<LiveCohortsClient> liveCohortsClient;

    private final Supplier<LiveReportsClient> liveReportsClient;

    private final Supplier<LiveTimeSeriesClient> liveTimeSeriesClient;

    public LiveStatsClient(ClientOptions clientOptions) {
        super(clientOptions);
        this.liveCohortsClient = Suppliers.memoize(() -> new LiveCohortsClient(clientOptions));
        this.liveReportsClient = Suppliers.memoize(() -> new LiveReportsClient(clientOptions));
        this.liveTimeSeriesClient = Suppliers.memoize(() -> new LiveTimeSeriesClient(clientOptions));
    }

    @Override
    public LiveCohortsClient cohorts() {
        return this.liveCohortsClient.get();
    }

    @Override
    public LiveReportsClient reports() {
        return this.liveReportsClient.get();
    }

    @Override
    public LiveTimeSeriesClient timeSeries() {
        return this.liveTimeSeriesClient.get();
    }
}
