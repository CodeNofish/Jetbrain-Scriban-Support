package cool.nofish.scriban.completion

data class ScribanFunctionHint(
    val name: String,
    val description: String,
    val group: String = "Scriban",
    val target: String? = null
)

object ScribanBuiltins {
    val ROOT_OBJECTS: List<ScribanFunctionHint> = listOf(
        h("array", "数组函数对象，提供列表的追加、筛选、排序、拼接等操作"),
        h("blank", "全局空白对象，与 empty 指向同一个空对象，用于判空或占位"),
        h("date", "日期函数对象，也可直接调用 date(text) 解析日期"),
        h("empty", "全局空对象，用于判空或占位"),
        h("html", "HTML 处理函数对象，提供转义、去标签、URL 编码等能力"),
        h("include", "按模板名加载并渲染另一个模板，后续参数直接传给被包含模板"),
        h("include_join", "批量包含多个模板并用分隔符拼接结果，支持前缀和后缀"),
        h("math", "数学函数对象，提供绝对值、取整、四舍五入、随机数等能力"),
        h("object", "通用对象与 JSON 函数对象，提供键/值、类型判断和 JSON 转换"),
        h("regex", "正则表达式函数对象，提供匹配、替换、切分和转义能力"),
        h("string", "字符串函数对象，提供大小写、截取、替换、哈希、Base64 等能力"),
        h("timespan", "时间间隔函数对象，用于创建和解析 TimeSpan")
    )

    val MEMBERS: Map<String, List<ScribanFunctionHint>> = mapOf(
        "array" to listOf(
            h("add", "在列表末尾追加一个值，返回新列表"),
            h("add_range", "在列表中追加一组值，即拼接两个列表"),
            h("any", "判断是否存在使函数返回 true 的元素"),
            h("compact", "移除列表中的所有 null"),
            h("concat", "拼接两个列表"),
            h("contains", "判断列表是否包含指定元素，支持枚举名或底层数值比较"),
            h("cycle", "按顺序循环输出列表元素，可用 group 分组避免互相干扰"),
            h("each", "对每个元素应用函数，返回转换后的惰性序列"),
            h("filter", "按函数条件筛选元素"),
            h("first", "返回第一个元素，空列表返回 null"),
            h("insert_at", "在指定索引插入元素，负数按 0 处理，不足补 null"),
            h("join", "用分隔符拼接元素，可选转换函数，并校验长度上限"),
            h("last", "返回最后一个元素，空列表返回 null"),
            h("limit", "只取前 N 个元素"),
            h("map", "按成员名提取每个元素的值组成新数组"),
            h("offset", "跳过前 N 个元素，返回剩余部分"),
            h("remove_at", "移除指定索引的元素，负数从末尾倒数"),
            h("reverse", "反转列表"),
            h("size", "返回元素个数"),
            h("sort", "稳定排序，可按成员名排序，NaN 与正负无穷有确定顺序"),
            h("uniq", "去重")
        ),
        "string" to listOf(
            h("append", "拼接两个字符串"),
            h("base64_decode", "将 Base64 文本解码为 UTF-8 字符串"),
            h("base64_encode", "将 UTF-8 字符串编码为 Base64"),
            h("capitalize", "首字符转大写"),
            h("capitalizewords", "每个单词首字母转大写"),
            h("contains", "判断是否包含子串"),
            h("downcase", "转小写，使用不变文化"),
            h("empty", "判断是否为 null 或空字符串"),
            h("ends_with", "判断是否以指定子串结尾"),
            h("equals_ignore_case", "忽略大小写比较两个字符串是否相等"),
            h("escape", "转义特殊字符，例如换行、双引号和反斜杠"),
            h("handleize", "生成 URL 友好的 slug，非字母数字转为连字符"),
            h("hmac_sha1", "计算带密钥的 HMAC-SHA1 哈希"),
            h("hmac_sha256", "计算带密钥的 HMAC-SHA256 哈希"),
            h("hmac_sha512", "计算带密钥的 HMAC-SHA512 哈希"),
            h("index_of", "返回子串首次出现的索引，可指定起始位置、数量和比较规则"),
            h("literal", "转为带双引号的字符串字面量并转义特殊字符"),
            h("lstrip", "移除左侧空白"),
            h("md5", "计算 MD5 哈希，返回小写十六进制"),
            h("pad_left", "左侧补空格到指定总长度"),
            h("pad_right", "右侧补空格到指定总长度"),
            h("pluralize", "按数值返回单数或复数形式"),
            h("prepend", "在字符串前拼接另一字符串"),
            h("remove", "移除所有指定子串"),
            h("remove_first", "移除第一处指定子串"),
            h("remove_last", "移除最后一处指定子串"),
            h("replace", "替换所有匹配子串"),
            h("replace_first", "替换第一处匹配子串，可从末尾开始"),
            h("rstrip", "移除右侧空白"),
            h("sha1", "计算 SHA-1 哈希"),
            h("sha256", "计算 SHA-256 哈希"),
            h("sha512", "计算 SHA-512 哈希"),
            h("size", "返回字符数"),
            h("slice", "从索引截取子串，负数从末尾倒数"),
            h("slice1", "与 slice 类似，但默认长度为 1，兼容 Liquid 的 slice"),
            h("split", "按子串拆分为数组并移除空项"),
            h("starts_with", "判断是否以指定子串开头"),
            h("strip", "移除首尾空白"),
            h("strip_newlines", "移除所有换行符"),
            h("to_double", "转为双精度浮点，失败返回 null"),
            h("to_float", "转为单精度浮点，失败返回 null"),
            h("to_int", "转为 32 位整数，失败返回 null"),
            h("to_long", "转为 64 位整数，失败返回 null"),
            h("truncate", "按字符数截断并追加省略号，省略号计入长度"),
            h("truncatewords", "按单词数截断并追加省略号"),
            h("upcase", "转大写，使用不变文化"),
            h("whitespace", "判断是否为 null、空字符串或仅空白")
        ),
        "math" to listOf(
            h("abs", "返回绝对值，支持所有数值类型"),
            h("ceil", "向上取整"),
            h("divided_by", "除法，除数为整数时结果向下取整并转回整数"),
            h("floor", "向下取整"),
            h("format", "按 .NET 标准数字格式字符串格式化，可指定文化"),
            h("is_number", "判断是否为数值，包含 BigInteger"),
            h("minus", "减法"),
            h("modulo", "取模"),
            h("plus", "加法"),
            h("random", "生成指定区间内的随机整数"),
            h("round", "四舍五入到整数或指定小数位"),
            h("times", "乘法"),
            h("uuid", "生成新的 UUID 字符串")
        ),
        "object" to listOf(
            h("default", "值为 null 或空字符串时返回默认值，纯空白不算空"),
            h("eval", "把字符串当作 Scriban 表达式求值，函数则调用"),
            h("eval_template", "把字符串当作完整模板渲染，函数则调用"),
            h("format", "按格式字符串格式化 IFormattable 对象"),
            h("from_json", "将 JSON 反序列化为 Scriban 值"),
            h("has_key", "判断字典是否包含指定键"),
            h("has_value", "判断字典是否包含键且值非 null"),
            h("keys", "获取对象或字典的全部成员名"),
            h("kind", "获取精确类型名，例如 int、double、bool、range、function"),
            h("size", "获取字符串长度、列表元素数或对象成员数"),
            h("to_json", "将 Scriban 值序列化为 JSON，带循环引用与长度保护"),
            h("typeof", "获取粗粒度类型名，例如 string、boolean、number、array、object"),
            h("values", "获取对象的全部成员值")
        ),
        "date" to listOf(
            h("add_days", "增加天数，可传入小数"),
            h("add_hours", "增加小时数"),
            h("add_milliseconds", "增加毫秒数"),
            h("add_minutes", "增加分钟数"),
            h("add_months", "增加月数"),
            h("add_seconds", "增加秒数"),
            h("add_years", "增加年数"),
            h("default_format", "默认日期格式 %d %b %Y，只读属性"),
            h("format", "读取或设置全局日期格式"),
            h("now", "当前本地时间的日期对象"),
            h("parse", "将文本解析为日期，支持 strftime 风格模式与文化设置"),
            h("parse_to_string", "解析日期后按输出格式重新格式化"),
            h("to_string", "按 strftime 风格格式把日期格式化为文本"),
            h("utc_now", "当前 UTC 时间的日期对象")
        ),
        "timespan" to listOf(
            h("from_days", "由天数创建时间间隔"),
            h("from_hours", "由小时数创建时间间隔"),
            h("from_milliseconds", "由毫秒数创建时间间隔"),
            h("from_minutes", "由分钟数创建时间间隔"),
            h("from_seconds", "由秒数创建时间间隔"),
            h("parse", "按 TimeSpan.Parse 规则解析文本"),
            h("zero", "零时长属性")
        ),
        "html" to listOf(
            h("escape", "HTML 编码，例如将 & 转义为 &amp;"),
            h("newline_to_br", "将换行符替换为 <br />"),
            h("strip", "移除文本中的所有 HTML 标签"),
            h("url_encode", "对 URL 组件进行百分号编码，空格转为 %20"),
            h("url_escape", "转义完整 URL，保留 URL 保留字符")
        ),
        "regex" to listOf(
            h("escape", "转义正则表达式元字符"),
            h("match", "查找第一个匹配，返回完整匹配和捕获组数组"),
            h("matches", "查找所有匹配，返回二维数组"),
            h("replace", "替换所有匹配，支持 \$0 等替换语法"),
            h("split", "按正则匹配位置切分文本"),
            h("unescape", "还原被转义的字符")
        )
    )

    private val targetDescriptions: Map<String, String> by lazy {
        (ROOT_OBJECTS.map { it.name to it.description } +
            MEMBERS.flatMap { (namespace, hints) ->
                hints.map { "$namespace.${it.name}" to it.description }
            }).toMap()
    }

    val LIQUID_ALIASES: List<ScribanFunctionHint> = listOf(
        "abs" to "math.abs",
        "append" to "string.append",
        "capitalize" to "string.capitalize",
        "ceil" to "math.ceil",
        "compact" to "array.compact",
        "concat" to "array.concat",
        "contains" to "array.contains",
        "cycle" to "array.cycle",
        "date" to "date",
        "default" to "object.default",
        "divided_by" to "math.divided_by",
        "downcase" to "string.downcase",
        "escape" to "html.escape",
        "first" to "array.first",
        "floor" to "math.floor",
        "join" to "array.join",
        "last" to "array.last",
        "lstrip" to "string.lstrip",
        "map" to "array.map",
        "minus" to "math.minus",
        "modulo" to "math.modulo",
        "plus" to "math.plus",
        "prepend" to "string.prepend",
        "remove" to "string.remove",
        "remove_first" to "string.remove_first",
        "replace" to "string.replace",
        "replace_first" to "string.replace_first",
        "reverse" to "array.reverse",
        "round" to "math.round",
        "rstrip" to "string.rstrip",
        "size" to "object.size",
        "slice" to "string.slice1",
        "sort" to "array.sort",
        "split" to "string.split",
        "strip" to "string.strip",
        "strip_html" to "html.strip",
        "strip_newlines" to "string.strip_newlines",
        "times" to "math.times",
        "truncate" to "string.truncate",
        "truncatewords" to "string.truncatewords",
        "uniq" to "array.uniq",
        "upcase" to "string.upcase"
    ).map { (alias, target) ->
        val targetDescription = targetDescriptions[target].orEmpty()
        ScribanFunctionHint(
            alias,
            "Liquid 兼容别名，等价于 $target：$targetDescription",
            "Liquid 别名",
            target
        )
    } + ScribanFunctionHint(
        "try_liquid_to_scriban",
        "将 Liquid 函数或表达式转换为 Scriban 表达式的工具函数",
        "Liquid 别名"
    )

    val ALL: List<ScribanFunctionHint> = ROOT_OBJECTS + MEMBERS.values.flatten() + LIQUID_ALIASES

    private fun h(name: String, description: String): ScribanFunctionHint =
        ScribanFunctionHint(name, description)
}
