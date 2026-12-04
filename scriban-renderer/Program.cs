using System.Text;
using System.Text.Json;
using Scriban;
using Scriban.Parsing;
using Scriban.Runtime;
using Scriban.Syntax;

if (args.Length is < 2 or > 3)
{
    Console.Error.WriteLine("Usage: ScribanRenderer <templatePath> <outputPath> [modelJsonPath]");
    return 2;
}

var templatePath = Path.GetFullPath(args[0]);
var outputPath = Path.GetFullPath(args[1]);
var modelPath = args.Length == 3 && !string.IsNullOrWhiteSpace(args[2])
    ? Path.GetFullPath(args[2])
    : null;

try
{
    if (!File.Exists(templatePath))
    {
        throw new FileNotFoundException($"Template file not found: {templatePath}");
    }

    var templateText = File.ReadAllText(templatePath);
    var template = Template.Parse(templateText, templatePath);
    if (template.HasErrors)
    {
        throw new InvalidOperationException(
            "Template parse error:\n" + string.Join("\n", template.Messages));
    }

    var model = BuildModel(modelPath);
    var templateDirectory = Path.GetDirectoryName(templatePath);
    if (string.IsNullOrEmpty(templateDirectory))
    {
        throw new InvalidOperationException($"Cannot resolve template directory for: {templatePath}");
    }

    var context = new TemplateContext
    {
        LoopLimit = 1_000_000,
        RecursiveLimit = 100,
        StrictVariables = false,
        TemplateLoader = new TemplateDirectoryLoader(templateDirectory)
    };
    context.PushGlobal(model);

    var rendered = template.Render(context);
    var outputDirectory = Path.GetDirectoryName(outputPath);
    if (!string.IsNullOrEmpty(outputDirectory))
    {
        Directory.CreateDirectory(outputDirectory);
    }

    File.WriteAllText(outputPath, rendered, new UTF8Encoding(encoderShouldEmitUTF8Identifier: false));
    Console.WriteLine(outputPath);
    return 0;
}
catch (Exception ex)
{
    Console.Error.WriteLine(ex.Message);
    return 1;
}

static ScriptObject BuildModel(string? modelPath)
{
    var model = new ScriptObject();
    if (modelPath is null)
    {
        return model;
    }

    if (!File.Exists(modelPath))
    {
        throw new FileNotFoundException($"Model file not found: {modelPath}");
    }

    using var document = JsonDocument.Parse(File.ReadAllText(modelPath));
    if (document.RootElement.ValueKind != JsonValueKind.Object)
    {
        throw new InvalidOperationException("Model root must be a JSON object.");
    }

    foreach (var property in document.RootElement.EnumerateObject())
    {
        model[property.Name] = ConvertJsonElement(property.Value);
    }

    return model;
}

static object? ConvertJsonElement(JsonElement element) => element.ValueKind switch
{
    JsonValueKind.String => element.GetString(),
    JsonValueKind.Number => element.TryGetInt64(out var integer) ? integer : element.GetDouble(),
    JsonValueKind.True => true,
    JsonValueKind.False => false,
    JsonValueKind.Null => null,
    JsonValueKind.Array => ConvertJsonArray(element),
    JsonValueKind.Object => ConvertJsonObject(element),
    _ => element.ToString()
};

static ScriptArray ConvertJsonArray(JsonElement element)
{
    var array = new ScriptArray();
    foreach (var item in element.EnumerateArray())
    {
        array.Add(ConvertJsonElement(item));
    }

    return array;
}

static ScriptObject ConvertJsonObject(JsonElement element)
{
    var result = new ScriptObject();
    foreach (var property in element.EnumerateObject())
    {
        result[property.Name] = ConvertJsonElement(property.Value);
    }

    return result;
}

internal sealed class TemplateDirectoryLoader : ITemplateLoader
{
    private static readonly StringComparison PathComparison =
        OperatingSystem.IsWindows() ? StringComparison.OrdinalIgnoreCase : StringComparison.Ordinal;

    private readonly string _root;

    public TemplateDirectoryLoader(string templateDirectory)
    {
        _root = Path.GetFullPath(templateDirectory);
        if (!_root.EndsWith(Path.DirectorySeparatorChar.ToString(), StringComparison.Ordinal))
        {
            _root += Path.DirectorySeparatorChar;
        }
    }

    public string GetPath(TemplateContext context, SourceSpan callerSpan, string templateName)
    {
        var templatePath = Path.GetFullPath(Path.Combine(_root, templateName));
        if (!templatePath.StartsWith(_root, PathComparison))
        {
            throw new ScriptRuntimeException(callerSpan, $"Include `{templateName}` is outside the template directory.");
        }

        return templatePath;
    }

    public string Load(TemplateContext context, SourceSpan callerSpan, string templatePath) =>
        File.ReadAllText(templatePath);

    public ValueTask<string?> LoadAsync(TemplateContext context, SourceSpan callerSpan, string templatePath) =>
        new(Load(context, callerSpan, templatePath));
}
