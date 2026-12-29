package com.suqi8.oshin.hook.phone

import kotlin.math.abs

/**
 * 一个核心工具对象，封装了所有从短信中解析验证码和公司名的复杂逻辑。
 */
object SmsCodeUtils {

    // --- 定义验证码的匹配优先级 ---
    private const val LEVEL_DIGITAL_6 = 4     // 6位纯数字，最优先
    private const val LEVEL_DIGITAL_4 = 3     // 4位纯数字
    private const val LEVEL_DIGITAL_OTHERS = 2// 其他长度的纯数字
    private const val LEVEL_TEXT = 1          // 数字+字母 混合
    private const val LEVEL_NONE = -1

    private val CHINESE_REGEX = "[\u4e00-\u9fa5]|。".toRegex()
    private val WHITESPACE_REGEX = "\\s+".toRegex()
    private val COMPANY_REGEX = "((?<=【)(.*?)(?=】))|((?<=\\[)(.*?)(?=]))".toRegex()
    private val URL_REGEX = "(?i)(?:https?://|www\\.)\\S+".toRegex()
    private val EMAIL_REGEX = "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}".toRegex()
    private val PLAIN_ALPHA_WORD_REGEX = "^[a-zA-Z\\u00C0-\\u024F\\u0400-\\u04FF]+$".toRegex()

    /**
     * 解析验证码的总入口。它会先尝试自定义规则，如果失败再使用默认规则。
     */
    @JvmStatic
    fun parseSmsCodeIfExists(content: String): String {
        return parseByDefaultRule(content)
    }

    /**
     * 从短信内容中解析出公司或应用名（通常在【】或[]中）。
     */
    fun parseCompany(content: String): String {
        return COMPANY_REGEX.findAll(content)
            .map { it.value }
            .joinToString(" ")
    }

    /**
     * 解析前先剔除 URL 和邮箱，避免链接参数（如 ?mCode=...）或域名片段被误识别。
     */
    private fun sanitizeContent(content: String): String {
        val withoutUrls = URL_REGEX.replace(content, " ")
        return EMAIL_REGEX.replace(withoutUrls, " ")
    }

    /**
     * 为英文/拉丁/西里尔等纯字母关键词自动补充单词边界，防止匹配到 mCode、barcode 等单词的子串。
     */
    private fun buildKeywordRegex(rule: String): Regex {
        val pattern = rule.split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("|") { token ->
                if (PLAIN_ALPHA_WORD_REGEX.matches(token)) {
                    "(?<![a-zA-Z0-9\\u00C0-\\u024F\\u0400-\\u04FF])${Regex.escape(token)}(?![a-zA-Z0-9\\u00C0-\\u024F\\u0400-\\u04FF])"
                } else {
                    token
                }
            }
        return runCatching { pattern.toRegex() }.getOrElse { rule.toRegex() }
    }

    /**
     * 使用通用的默认规则来解析验证码。
     */
    private fun parseByDefaultRule(content: String): String {
        val sanitized = sanitizeContent(content)
        val keywordRegex = buildKeywordRegex(smsRule)
        val keywordMatch = keywordRegex.find(sanitized) ?: return ""

        val codeRegex = if (sanitized.contains(CHINESE_REGEX)) {
            "(?<![a-zA-Z0-9_])[a-zA-Z0-9]{4,8}(?![a-zA-Z0-9_])".toRegex()
        } else {
            "(?<![0-9_])[0-9]{4,8}(?![0-9_])".toRegex()
        }

        // 先在保留空格的清洗文本中提取，避免将关键词与候选码粘连
        val directResult = getSmsCode(codeRegex, keywordMatch, sanitized)
        if (directResult.isNotEmpty()) {
            return directResult
        }

        // 若未命中（例如带空格分隔的“884 920”），再去空白后兜底匹配一次
        val compact = sanitized.replace(WHITESPACE_REGEX, "")
        val compactKeywordMatch = keywordRegex.find(compact) ?: return ""
        return getSmsCode(codeRegex, compactKeywordMatch, compact)
    }

    /**
     * 最核心的智能解析方法，通过一系列启发式规则找到最佳验证码。
     */
    private fun getSmsCode(codeRegex: Regex, keywordMatch: MatchResult, content: String): String {
        val keyword = keywordMatch.value
        val keywordStart = keywordMatch.range.first

        // 1. 找出所有候选码：必须至少包含 1 位数字（拒绝纯字母误判），且不能与关键词自身相同
        val possibleMatches = codeRegex.findAll(content)
            .filter { match ->
                val value = match.value
                value.any { it.isDigit() } && !value.equals(keyword, ignoreCase = true)
            }
            .toList()
        if (possibleMatches.isEmpty()) return ""

        // 2. 筛选出离“关键字”30个字符内的候选码，如果没有则考虑所有
        val filteredMatches = possibleMatches.filter { match ->
            abs(match.range.first - keywordStart) <= 30
        }.ifEmpty { possibleMatches }

        // 3. 根据格式和距离，给每个候选码打分，选出最优的那个
        var bestCode = ""
        var maxMatchLevel = LEVEL_NONE
        var minDistance = content.length + 1

        for (match in filteredMatches) {
            val code = match.value
            val currentLevel = getMatchLevel(code)
            if (currentLevel <= LEVEL_NONE) continue

            val currentDistance = abs(match.range.first - keywordStart)
            if (currentLevel > maxMatchLevel || (currentLevel == maxMatchLevel && currentDistance < minDistance)) {
                maxMatchLevel = currentLevel
                minDistance = currentDistance
                bestCode = code
            }
        }
        return bestCode
    }

    /**
     * 根据字符串格式，判断其作为验证码的“匹配等级”或“优先级”。
     */
    private fun getMatchLevel(matchedStr: String): Int = when {
        matchedStr.matches("^[0-9]{6}$".toRegex()) -> LEVEL_DIGITAL_6
        matchedStr.matches("^[0-9]{4}$".toRegex()) -> LEVEL_DIGITAL_4
        matchedStr.matches("^[0-9]+$".toRegex()) -> LEVEL_DIGITAL_OTHERS
        matchedStr.matches("^[a-zA-Z]+$".toRegex()) -> LEVEL_NONE
        else -> LEVEL_TEXT
    }
}
