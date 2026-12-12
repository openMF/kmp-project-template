// Disable webpack's source-map pass for the PRODUCTION web bundle.
//
// The Compose/Skiko Kotlin/JS output is large enough that webpack's source-map stage (the
// "Cannot rewrite paths in JavaScript source maps: Too many sources" rewrite) balloons the Node
// webpack process's memory. On a 16 GB `ubuntu-latest` CI runner that peak, stacked on top of the
// Gradle daemon (-Xmx6g) and the Kotlin compile daemon (-Xmx4g), crosses the machine's memory
// ceiling and the hosted VM is reclaimed mid-task — surfacing as "The runner has received a
// shutdown signal … The operation was canceled." ~1–2 min into `:cmp-web:jsBrowserProductionWebpack`.
// The bare template bundle stays under the ceiling; a full fork with many feature modules does not.
// A deployed production web app never serves these source maps, so dropping them costs nothing and
// is the single biggest reduction in the webpack step's peak RSS.
//
// Production only — `config.mode` is "development" for the dev-server, which keeps full maps for DX.
if (config.mode === 'production') {
    config.devtool = false;
}
