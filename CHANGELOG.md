<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# Scriban Support Changelog

## [Unreleased]

### Added

- Scriban file types for `.scriban`, `.sbn`, text, HTML and C# template variants.
- Lexer-based syntax highlighting for scripts and embedded `{{ ... }}` snippets.
- Bracket matching, auto-closing/surrounding pairs, commenter and VSCode-compatible indentation rules.
- JUnit tests for file type registration, lexer tokens, highlighting and editor rules.
- Platform-only dependency and compatibility verification for all major JetBrains IDEs, with a GitHub Actions verification workflow.
- **Run Scriban Template** editor context action with a bundled .NET 8 Scriban renderer, optional JSON model and local output file.
- Model JSON auto-detection, relative `include` support and generated-file notification.

### Fixed

- Replaced the deprecated `FileEditorManager.openFile(VirtualFile, boolean)` call with `OpenFileDescriptor.navigate(true)` reported by Plugin Verifier.
