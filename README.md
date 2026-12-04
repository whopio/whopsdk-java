# Whop Java SDK

Call the Whop API from Java or Android.

## Install

Use Java 8 or later. Add this repository to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://whopio.github.io/whopsdk-java/")
            content { includeGroup("com.whop.api") }
        }
    }
}
```

Add this dependency to your app:

```kotlin
dependencies {
    implementation("com.whop.api:whop-java:2.8.1")
}
```

## Read products

This example reads public products from the test environment.

```java
import com.whop.api.WhopApiClient;
import com.whop.api.core.Environment;
import com.whop.api.resources.products.requests.ListProductsRequest;

public class ReadProducts {
    public static void main(String[] args) {
        try (WhopApiClient client = WhopApiClient.builder()
                .environment(Environment.SANDBOX)
                .build()) {
            int count = client.products()
                    .list(ListProductsRequest.builder().first(1).build())
                    .getItems().size();
            System.out.println(count);
        }
    }
}
```

On Android, run these calls on a background thread.
Pass your API key to `.token(...)` to create products.
Keep business API keys on your server.

## Verify a webhook

`WebhookVerifier.unwrap` checks the signature Whop sends with every webhook delivery and returns the parsed body.

<!-- snippet context: byte[] rawBody, java.util.Map<String, java.util.List<String>> headers, String webhookSecret -->
```java
import com.fasterxml.jackson.databind.JsonNode;
import com.whop.api.helpers.WebhookVerifier;

JsonNode event = WebhookVerifier.unwrap(rawBody, headers, webhookSecret);
```

Pass the raw request body, its headers and the endpoint's `ws_` signing secret exactly as Whop shows it. A missing signature header, a signature that does not match, or a timestamp more than five minutes from now throws `WebhookVerificationException`.

## Watch a live read

A live read answers now and again each time its answer changes. `Whop` is a `WhopApiClient` whose resource clients carry `watch` and `waitFor` beside each live read; both take exactly the read's parameters.

<!-- snippet context: String apiKey -->
```java
import com.whop.api.Whop;
import com.whop.api.WhopApiClient;
import com.whop.api.live.LiveStream;
import com.whop.api.resources.stats.cohorts.requests.BuildCohortsRequest;
import com.whop.api.resources.stats.cohorts.types.BuildCohortsRequestInterval;
import com.whop.api.resources.stats.cohorts.types.BuildCohortsResponse;

Whop whop = Whop.of(WhopApiClient.builder().token(apiKey).build());
BuildCohortsRequest request = BuildCohortsRequest.builder()
        .metrics("<metrics>")
        .anchor("<anchor>")
        .interval(BuildCohortsRequestInterval.DAY)
        .build();

try (LiveStream<BuildCohortsResponse> answers = whop.stats().cohorts().watchBuild(request)) {
    for (BuildCohortsResponse answer : answers) {
        System.out.println(answer);
    }
}
```

The stream reconnects on its own and ends when the read stops being live. `close()` from another thread ends the loop and closes the connection. `waitForBuild` takes the same parameters, then `until`, `failWhen` and `timeout`, and returns the first answer `until` accepts.

`watch` asks the API to send only what changed and applies it, so each answer is still the whole answer.

[Android and Maven setup](INSTALL.md) · [API reference](reference.md)
