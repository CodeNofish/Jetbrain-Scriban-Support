# Scriban Support

IntelliJ Platform plugin for the [Scriban](https://github.com/lunet-io/scriban) template language.
Its behavior is aligned with the [Scriban VSCode extension](https://github.com/lunet-io/scriban-vscode).

## Features

- Registers Scriban file types with syntax highlighting for keywords, booleans, numbers, strings, escapes, comments and brackets.
- Highlights Scriban snippets inside mixed templates delimited by `{{ ... }}` and `{%{ ... }%}`.
- Provides lightweight HTML/C# host highlighting for mixed template files.
- Supports `#` line comments, `{%{ ... }%}` block comments, bracket matching, auto-closing/surrounding pairs, and VSCode-compatible indentation rules.
- Adds **Run Scriban Template** to the editor context menu: renders the current `.scriban`/`.sbn`/variant template to a local file using the bundled Scriban renderer.
- Auto-detects a model JSON file next to the template (`<name>.json`, `<name>.model.json` or `model.json`), or lets you choose one in the run dialog.

## Running a template

Right-click an open Scriban template and choose **Run Scriban Template**. Select the optional model JSON and the output file, then click **Run**. The generated file is saved locally and opened in the editor when rendering succeeds.

The bundled renderer is a .NET 8 console app using the official `Scriban` NuGet package, so the IDE machine needs the .NET 8 runtime. Set `SCRIBAN_DOTNET` to a custom `dotnet` executable path if it is not on `PATH`. `include` directives are resolved relative to the template file's directory.

## Supported IDEs

The plugin depends only on `com.intellij.modules.platform`, so it can be installed in any JetBrains IDE built on that module, including:

- IntelliJ IDEA
- PyCharm
- Rider
- GoLand
- CLion
- WebStorm
- PhpStorm
- RubyMine
- DataGrip
- DataSpell
- Android Studio
- RustRover
- Other JetBrains IDEs built on `com.intellij.modules.platform`

Run `./gradlew verifyPlugin` to check the plugin archive against all of these products with IntelliJ Plugin Verifier. The `verify.yml` GitHub Actions workflow runs the same verification on pushes, pull requests and manual dispatch, and uploads the report as an artifact.

## File extensions

| File type | Extensions |
|---|---|
| Scriban Script | `.scriban`, `.sbn` |
| Scriban Text | `.scriban-txt`, `.sbn-txt`, `.sbntxt` |
| Scriban HTML | `.scriban-html`, `.scriban-htm`, `.sbn-html`, `.sbn-htm`, `.sbnhtml`, `.sbnhtm` |
| Scriban CSharp | `.scriban-cs`, `.sbn-cs`, `.sbncs` |

## Build and test

```bash
./gradlew check
```

On Windows use `gradlew.bat check`.
`check` runs the JUnit unit tests covering file type registration, lexer tokens, highlighting mappings, editor rules and template runner helpers.
`buildPlugin` also publishes the bundled .NET renderer into the plugin archive; a .NET 8 SDK is required for that step.

## CI/CD

- `build.yml` runs `check` and `buildPlugin` on pushes, pull requests and manual dispatch, and uploads the plugin ZIP as an artifact.
- `verify.yml` runs IntelliJ Plugin Verifier across all supported IDE products and uploads the verification report.
- `publish.yml` publishes to JetBrains Marketplace when a GitHub Release is published, or when triggered manually with a version input. The `v` prefix of a release tag is stripped automatically.

To enable publishing, add a repository secret named `JETBRAINS_MARKETPLACE_TOKEN` containing a JetBrains Marketplace permanent token with plugin upload permission. Publishing uses the `publishPlugin` task; set `JETBRAINS_MARKETPLACE_TOKEN` locally to publish from your machine.

## License

[MIT](LICENSE)
