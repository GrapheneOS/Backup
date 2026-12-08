// The browser tests show composables that read Compose resources, which they fetch from
// ./composeResources next to the test page. Karma serves the test package under /base, so the
// resources are served from there and their path is forwarded to it.
config.files.push({
    pattern: "kotlin/composeResources/**/*",
    included: false,
    served: true,
    watched: false,
});
config.proxies["/composeResources/"] = "/base/kotlin/composeResources/";
