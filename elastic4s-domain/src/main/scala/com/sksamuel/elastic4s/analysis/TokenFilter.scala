package com.sksamuel.elastic4s.analysis

import com.sksamuel.elastic4s.json.{XContentBuilder, XContentFactory}
import com.sksamuel.elastic4s.ext.OptionImplicits.*

trait TokenFilter {
  def name: String
  def build: XContentBuilder
}

case class SynonymTokenFilter(
    override val name: String,
    path: Option[String] = None,
    synonyms: Set[String] = Set.empty,
    format: Option[String] = None,
    expand: Option[Boolean] = None,
    updateable: Option[Boolean] = None,
    lenient: Option[Boolean] = None,
    synonymsSet: Option[String] = None,
    synonymsSets: Seq[String] = Nil
) extends TokenFilter {
  require(
    synonymsSet.isDefined || synonymsSets.nonEmpty || path.isDefined || synonyms.nonEmpty,
    "synonym requires either `synonyms_set`, `synonyms_path` or `synonyms` to be configured"
  )

  private def allSynonymsSets: Seq[String] = synonymsSet.toSeq ++ synonymsSets

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "synonym")
    if (allSynonymsSets.size == 1) b.field("synonyms_set", allSynonymsSets.head)
    else if (allSynonymsSets.size > 1) b.array("synonyms_set", allSynonymsSets.toArray)
    else if (path.nonEmpty) path.foreach(b.field("synonyms_path", _))
    else b.array("synonyms", synonyms.toArray)
    format.foreach(b.field("format", _))
    updateable.foreach(b.field("updateable", _))
    expand.foreach(b.field("expand", _))
    lenient.foreach(b.field("lenient", _))
    b
  }

  def path(path: String): SynonymTokenFilter                      = copy(path = Some(path))
  def synonyms(synonyms: Iterable[String]): SynonymTokenFilter    = copy(synonyms = synonyms.toSet)
  def format(format: String): SynonymTokenFilter                  = copy(format = format.some)
  def expand(expand: Boolean): SynonymTokenFilter                 = copy(expand = expand.some)
  def updateable(updateable: Boolean): SynonymTokenFilter         = copy(updateable = updateable.some)
  def lenient(lenient: Boolean): SynonymTokenFilter               = copy(lenient = lenient.some)
  def synonymsSet(synonymsSet: String): SynonymTokenFilter        = copy(synonymsSet = synonymsSet.some)
  def synonymsSets(synonymsSets: Seq[String]): SynonymTokenFilter = copy(synonymsSets = synonymsSets)
}

case class WordDelimiterGraphTokenFilter(
    override val name: String,
    preserveOriginal: Option[Boolean] = None,
    catenateNumbers: Option[Boolean] = None,
    catenateWords: Option[Boolean] = None,
    catenateAll: Option[Boolean] = None,
    generateWordParts: Option[Boolean] = None,
    generateNumberParts: Option[Boolean] = None,
    protectedWords: Option[String] = None,
    protectedWordsPath: Option[String] = None,
    splitOnCaseChange: Option[Boolean] = None,
    splitOnNumerics: Option[Boolean] = None,
    stemEnglishPossessive: Option[Boolean] = None,
    typeTable: Option[String] = None,
    typeTablePath: Option[String] = None,
    adjustOffsets: Option[Boolean] = None,
    ignoreKeywords: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "word_delimiter_graph")
    adjustOffsets.foreach(b.field("adjust_offsets", _))
    preserveOriginal.foreach(b.field("preserve_original", _))
    catenateNumbers.foreach(b.field("catenate_numbers", _))
    catenateWords.foreach(b.field("catenate_words", _))
    catenateAll.foreach(b.field("catenate_all", _))
    generateWordParts.foreach(b.field("generate_word_parts", _))
    generateNumberParts.foreach(b.field("generate_number_parts", _))
    ignoreKeywords.foreach(b.field("ignore_keywords", _))
    protectedWords.foreach(b.field("protected_words", _))
    protectedWordsPath.foreach(b.field("protected_words_path", _))
    splitOnCaseChange.foreach(b.field("split_on_case_change", _))
    splitOnNumerics.foreach(b.field("split_on_numerics", _))
    stemEnglishPossessive.foreach(b.field("stem_english_possessive", _))
    typeTable.foreach(b.field("type_table", _))
    typeTablePath.foreach(b.field("type_table_path", _))
    b
  }

  def adjustOffsets(bool: Boolean): WordDelimiterGraphTokenFilter         = copy(adjustOffsets = bool.some)
  def generateWordParts(bool: Boolean): WordDelimiterGraphTokenFilter     = copy(generateWordParts = bool.some)
  def generateNumberParts(bool: Boolean): WordDelimiterGraphTokenFilter   = copy(generateNumberParts = bool.some)
  def catenateWords(bool: Boolean): WordDelimiterGraphTokenFilter         = copy(catenateWords = bool.some)
  def catenateNumbers(bool: Boolean): WordDelimiterGraphTokenFilter       = copy(catenateNumbers = bool.some)
  def catenateAll(bool: Boolean): WordDelimiterGraphTokenFilter           = copy(catenateAll = bool.some)
  def ignoreKeywords(bool: Boolean): WordDelimiterGraphTokenFilter        = copy(ignoreKeywords = bool.some)
  def splitOnCaseChange(bool: Boolean): WordDelimiterGraphTokenFilter     = copy(splitOnCaseChange = bool.some)
  def preserveOriginal(bool: Boolean): WordDelimiterGraphTokenFilter      = copy(preserveOriginal = bool.some)
  def protectedWords(words: String): WordDelimiterGraphTokenFilter        = copy(protectedWords = words.some)
  def protectedWordsPath(path: String): WordDelimiterGraphTokenFilter     = copy(protectedWordsPath = path.some)
  def splitOnNumerics(bool: Boolean): WordDelimiterGraphTokenFilter       = copy(splitOnNumerics = bool.some)
  @deprecated("Use stemEnglishPossessive instead", "9.1.1")
  def stemEnglishPossesive(bool: Boolean): WordDelimiterGraphTokenFilter  = copy(stemEnglishPossessive = bool.some)
  def stemEnglishPossessive(bool: Boolean): WordDelimiterGraphTokenFilter = copy(stemEnglishPossessive = bool.some)
  def typeTable(table: String): WordDelimiterGraphTokenFilter             = copy(typeTable = table.some)
  def typeTablePath(path: String): WordDelimiterGraphTokenFilter          = copy(typeTablePath = path.some)
}

case class SynonymGraphTokenFilter(
    override val name: String,
    path: Option[String] = None,
    synonyms: Set[String] = Set.empty,
    format: Option[String] = None,
    expand: Option[Boolean] = None,
    updateable: Option[Boolean] = None,
    lenient: Option[Boolean] = None,
    synonymsSet: Option[String] = None,
    synonymsSets: Seq[String] = Nil
) extends TokenFilter {

  require(
    synonymsSet.isDefined || synonymsSets.nonEmpty || path.isDefined || synonyms.nonEmpty,
    "synonym requires either `synonyms_set`, `synonyms_path` or `synonyms` to be configured"
  )

  private def allSynonymsSets: Seq[String] = synonymsSet.toSeq ++ synonymsSets

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "synonym_graph")
    if (allSynonymsSets.size == 1) b.field("synonyms_set", allSynonymsSets.head)
    else if (allSynonymsSets.size > 1) b.array("synonyms_set", allSynonymsSets.toArray)
    else if (path.nonEmpty) path.foreach(b.field("synonyms_path", _))
    else b.array("synonyms", synonyms.toArray)
    format.foreach(b.field("format", _))
    updateable.foreach(b.field("updateable", _))
    expand.foreach(b.field("expand", _))
    lenient.foreach(b.field("lenient", _))
    b
  }

  def path(path: String): SynonymGraphTokenFilter                      = copy(path = Some(path))
  def synonyms(synonyms: Iterable[String]): SynonymGraphTokenFilter    = copy(synonyms = synonyms.toSet)
  def format(format: String): SynonymGraphTokenFilter                  = copy(format = Some(format))
  def expand(expand: Boolean): SynonymGraphTokenFilter                 = copy(expand = expand.some)
  def updateable(updateable: Boolean): SynonymGraphTokenFilter         = copy(updateable = updateable.some)
  def lenient(lenient: Boolean): SynonymGraphTokenFilter               = copy(lenient = lenient.some)
  def synonymsSet(synonymsSet: String): SynonymGraphTokenFilter        = copy(synonymsSet = synonymsSet.some)
  def synonymsSets(synonymsSets: Seq[String]): SynonymGraphTokenFilter = copy(synonymsSets = synonymsSets)
}

case class TruncateTokenFilter(override val name: String, length: Int) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "truncate")
    b.field("length", length)
    b
  }
}

case class LengthTokenFilter(override val name: String, min: Option[Int] = None, max: Option[Int] = None)
    extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "length")
    min.foreach(b.field("min", _))
    max.foreach(b.field("max", _))
    b
  }

  def min(min: Int): LengthTokenFilter = copy(min = min.some)
  def max(max: Int): LengthTokenFilter = copy(max = max.some)
}

case class UniqueTokenFilter(override val name: String, onlyOnSamePosition: Boolean) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "unique")
    b.field("only_on_same_position", onlyOnSamePosition)
    b
  }
}

case class KeywordMarkerTokenFilter(
    override val name: String,
    keywords: Seq[String] = Nil,
    keywordsPath: Option[String] = None,
    keywordsPattern: Option[String] = None,
    ignoreCase: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "keyword_marker")

    if (keywords.nonEmpty)
      b.array("keywords", keywords.toArray)

    keywordsPath.foreach(b.field("keywords_path", _))
    keywordsPattern.foreach(b.field("keywords_pattern", _))
    ignoreCase.foreach(b.field("ignore_case", _))
    b
  }

  def keywords(keywords: Seq[String]): KeywordMarkerTokenFilter        = copy(keywords = keywords)
  def keywords(first: String, rest: String*): KeywordMarkerTokenFilter = copy(keywords = first +: rest)
  def keywordsPath(path: String): KeywordMarkerTokenFilter             = copy(keywordsPath = path.some)
  def keywordsPattern(pattern: String): KeywordMarkerTokenFilter       = copy(keywordsPattern = pattern.some)
  def ignoreCase(ignoreCase: Boolean): KeywordMarkerTokenFilter        = copy(ignoreCase = ignoreCase.some)
}

case class ElisionTokenFilter(
    override val name: String,
    articles: Seq[String] = Nil,
    articlesPath: Option[String] = None,
    articlesCase: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "elision")
    b.array("articles", articles.toArray)
    articlesPath.foreach(b.field("articles_path", _))
    articlesCase.foreach(b.field("articles_case", _))
    b
  }

  def articles(articles: Seq[String]): ElisionTokenFilter        = copy(articles = articles)
  def articles(first: String, rest: String*): ElisionTokenFilter = copy(articles = first +: rest)
  def articlesPath(articlesPath: String): ElisionTokenFilter     = copy(articlesPath = articlesPath.some)
  def articlesCase(articlesCase: Boolean): ElisionTokenFilter    = copy(articlesCase = articlesCase.some)
}

case class KeepWordsTokenFilter(
    override val name: String,
    keepWords: Seq[String] = Nil,
    keepWordsPath: Option[String] = None,
    keepWordsCase: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "keep")
    b.array("keep_words", keepWords.toArray)
    keepWordsPath.foreach(b.field("keep_words_path", _))
    keepWordsCase.foreach(b.field("keep_words_case", _))
    b
  }

  def keepWords(keepWords: Seq[String]): KeepWordsTokenFilter       = copy(keepWords = keepWords)
  def keepWords(first: String, rest: String*): KeepWordsTokenFilter = copy(keepWords = first +: rest)
  def keepWordsPath(keepWordsPath: String): KeepWordsTokenFilter    = copy(keepWordsPath = keepWordsPath.some)
  def keepWordsCase(keepWordsCase: Boolean): KeepWordsTokenFilter   = copy(keepWordsCase = keepWordsCase.some)
}

case class LimitTokenCountTokenFilter(
    override val name: String,
    maxTokenCount: Option[Int] = None,
    consumeAllTokens: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "limit")
    maxTokenCount.foreach(b.field("max_token_count", _))
    consumeAllTokens.foreach(b.field("consume_all_tokens", _))
    b
  }

  def maxTokenCount(maxTokenCount: Int): LimitTokenCountTokenFilter           = copy(maxTokenCount = maxTokenCount.some)
  def consumeAllTokens(consumeAllTokens: Boolean): LimitTokenCountTokenFilter =
    copy(consumeAllTokens = consumeAllTokens.some)
}

case class StopTokenFilter(
    override val name: String,
    language: Option[String] = None,
    stopwords: Iterable[String] = Nil,
    stopwordsPath: Option[String] = None,
    removeTrailing: Option[Boolean] = None,
    ignoreCase: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "stop")
    if (stopwords.nonEmpty)
      b.array("stopwords", stopwords.toArray)
    language.foreach(b.field("stopwords", _))
    stopwordsPath.foreach(b.field("stopwords_path", _))
    ignoreCase.foreach(b.field("ignore_case", _))
    removeTrailing.foreach(b.field("remove_trailing", _))
    b
  }

  def ignoreCase(boolean: Boolean): StopTokenFilter                 = copy(ignoreCase = boolean.some)
  def removeTrailing(boolean: Boolean): StopTokenFilter             = copy(removeTrailing = boolean.some)
  @deprecated(
    "enablePositionIncrements is not supported anymore",
    "9.1.1"
  ) def enablePositionIncrements(boolean: Boolean): StopTokenFilter = this
  def language(language: String): StopTokenFilter                   = copy(language = language.some)
  def stopwords(stopwords: Iterable[String]): StopTokenFilter       = copy(stopwords = stopwords)
  def stopwords(stopwords: String, rest: String*): StopTokenFilter  = copy(stopwords = stopwords +: rest)
  def stopwordsPath(path: String): StopTokenFilter                  = copy(stopwordsPath = path.some)
}

object StopTokenFilter {
  @deprecated("Use apply without enablePositionIncrements parameter instead", "9.1.1")
  def apply(
      name: String,
      language: Option[String],
      stopwords: Iterable[String],
      stopwordsPath: Option[String],
      enablePositionIncrements: Option[Boolean],
      removeTrailing: Option[Boolean],
      ignoreCase: Option[Boolean]
  ): StopTokenFilter =
    StopTokenFilter(name, language, stopwords, stopwordsPath, removeTrailing, ignoreCase)
}

object NamedStopTokenFilter {
  val Arabic     = "_arabic_"
  val Armenian   = "_armenian_"
  val Basque     = "_basque_"
  val Brazilian  = "_brazilian_"
  val Bulgarian  = "_bulgarian_"
  val Catalan    = "_catalan_"
  val Czech      = "_czech_"
  val Danish     = "_danish_"
  val Dutch      = "_dutch_"
  val English    = "_english_"
  val Finnish    = "_finnish_"
  val French     = "_french_"
  val Galician   = "_galician_"
  val German     = "_german_"
  val Greek      = "_greek_"
  val Hindi      = "_hindi_"
  val Hungarian  = "_hungarian_"
  val Indonesian = "_indonesian_"
  val Italian    = "_italian_"
  val Norwegian  = "_norwegian_"
  val Persian    = "_persian_"
  val Portuguese = "_portuguese_"
  val Romanian   = "_romanian_"
  val Russian    = "_russian_"
  val Spanish    = "_spanish_"
  val Swedish    = "_swedish_"
  val Turkish    = "_turkish_"
}

case class PatternCaptureTokenFilter(
    override val name: String,
    patterns: Seq[String] = Nil,
    preserveOriginal: Boolean = true
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "pattern_capture")
    if (patterns.nonEmpty)
      b.array("patterns", patterns.toArray)
    b.field("preserve_original", preserveOriginal)
    b
  }

  def patterns(patterns: Seq[String]): PatternCaptureTokenFilter             = copy(patterns = patterns)
  def patterns(first: String, rest: String*): PatternCaptureTokenFilter      = copy(patterns = first +: rest)
  def preserveOriginal(preserveOriginal: Boolean): PatternCaptureTokenFilter = copy(preserveOriginal = preserveOriginal)
}

case class HunspellTokenFilter(
    override val name: String,
    locale: String,
    dedup: Option[Boolean] = None,
    longestOnly: Option[Boolean] = None,
    dictionary: Option[String] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "hunspell")
    b.field("locale", locale)
    dictionary.foreach(b.field("dictionary", _))
    dedup.foreach(b.field("dedup", _))
    longestOnly.foreach(b.field("longest_only", _))
    b
  }

  def locale(locale: String): HunspellTokenFilter            = copy(locale = locale)
  def longestOnly(longestOnly: Boolean): HunspellTokenFilter = copy(longestOnly = longestOnly.some)
  def dedup(dedup: Boolean): HunspellTokenFilter             = copy(dedup = dedup.some)
  def dictionary(dictionary: String): HunspellTokenFilter    = copy(dictionary = dictionary.some)
}

case class PatternReplaceTokenFilter(
    override val name: String,
    pattern: String,
    replacement: String,
    all: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "pattern_replace")
    b.field("pattern", pattern)
    b.field("replacement", replacement)
    all.foreach(b.field("all", _))
    b
  }

  def pattern(p: String): PatternReplaceTokenFilter     = copy(pattern = p)
  def replacement(r: String): PatternReplaceTokenFilter = copy(replacement = r)
  def all(all: Boolean): PatternReplaceTokenFilter      = copy(all = all.some)
}

case class CommonGramsTokenFilter(
    override val name: String,
    commonWords: Iterable[String] = Nil,
    commonWordsPath: Option[String] = None,
    ignoreCase: Option[Boolean] = None,
    queryMode: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "common_grams")
    if (commonWords.nonEmpty)
      b.array("common_words", commonWords.toArray)
    commonWordsPath.foreach(b.field("common_words_path", _))
    ignoreCase.foreach(b.field("ignore_case", _))
    queryMode.foreach(b.field("query_mode", _))
    b
  }

  def commonWords(words: Iterable[String]): CommonGramsTokenFilter      = copy(commonWords = words)
  def commonWords(first: String, rest: String*): CommonGramsTokenFilter = copy(commonWords = first +: rest)
  def ignoreCase(ignoreCase: Boolean): CommonGramsTokenFilter           = copy(ignoreCase = ignoreCase.some)
  def queryMode(queryMode: Boolean): CommonGramsTokenFilter             = copy(queryMode = queryMode.some)
  def commonWordsPath(path: String): CommonGramsTokenFilter             = copy(commonWordsPath = path.some)
}

case class EdgeNGramTokenFilter(
    override val name: String,
    minGram: Int,
    maxGram: Int,
    @deprecated(
      "The side parameter is deprecated and will be removed. Use a reverse before and after the edge_ngram instead",
      "9.1.1"
    ) side: Option[String] = None,
    preserveOriginal: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "edge_ngram")
    b.field("min_gram", minGram)
    b.field("max_gram", maxGram)
    side.foreach(b.field("side", _))
    preserveOriginal.foreach(b.field("preserve_original", _))
    b
  }

  def minMaxGrams(min: Int, max: Int): EdgeNGramTokenFilter     = copy(minGram = min, maxGram = max)
  def minGram(min: Int): EdgeNGramTokenFilter                   = copy(minGram = min)
  def maxGram(max: Int): EdgeNGramTokenFilter                   = copy(maxGram = max)
  @deprecated(
    "The side parameter is deprecated and will be removed. Use a reverse before and after the edge_ngram instead",
    "9.1.1"
  ) def side(side: String): EdgeNGramTokenFilter                = copy(side = side.some)
  def preserveOriginal(preserve: Boolean): EdgeNGramTokenFilter = copy(preserveOriginal = preserve.some)
}

case class NGramTokenFilter(
    override val name: String,
    minGram: Option[Int] = None,
    maxGram: Option[Int] = None,
    preserveOriginal: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "ngram")
    minGram.foreach(b.field("min_gram", _))
    maxGram.foreach(b.field("max_gram", _))
    preserveOriginal.foreach(b.field("preserve_original", _))
    b
  }

  def minMaxGrams(min: Int, max: Int): NGramTokenFilter             = copy(minGram = min.some, maxGram = max.some)
  def minGram(min: Int): NGramTokenFilter                           = copy(minGram = min.some)
  def maxGram(max: Int): NGramTokenFilter                           = copy(maxGram = max.some)
  def preserveOriginal(preserveOriginal: Boolean): NGramTokenFilter = copy(preserveOriginal = preserveOriginal.some)
}

case class SnowballTokenFilter(override val name: String, language: String) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "snowball")
    b.field("language", language)
    b
  }

  def lang(l: String): SnowballTokenFilter = copy(language = l)
}

case class StemmerTokenFilter(override val name: String, lang: String) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "stemmer")
    b.field("name", lang)
    b
  }

  def lang(l: String): StemmerTokenFilter = copy(lang = l)
}

case class StemmerOverrideTokenFilter(
    override val name: String,
    rules: Seq[String] = Nil,
    rulesPath: Option[String] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "stemmer_override")
    if (rules.nonEmpty)
      b.array("rules", rules.toArray)
    rulesPath.foreach(b.field("rules_path", _))
    b
  }

  def rules(rules: Array[String]): StemmerOverrideTokenFilter = copy(rules = rules.toIndexedSeq)
  def rulesPath(path: String): StemmerOverrideTokenFilter     = copy(rulesPath = path.some)
}

case class WordDelimiterTokenFilter(
    override val name: String,
    generateWordParts: Option[Boolean] = None,
    generateNumberParts: Option[Boolean] = None,
    catenateWords: Option[Boolean] = None,
    catenateNumbers: Option[Boolean] = None,
    catenateAll: Option[Boolean] = None,
    splitOnCaseChange: Option[Boolean] = None,
    protectedWords: Option[String] = None,
    protectedWordsPath: Option[String] = None,
    preserveOriginal: Option[Boolean] = None,
    splitOnNumerics: Option[Boolean] = None,
    stemEnglishPossesive: Option[Boolean] = None,
    typeTable: Option[String] = None,
    typeTablePath: Option[String] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "word_delimiter")
    generateWordParts.foreach(b.field("generate_word_parts", _))
    generateNumberParts.foreach(b.field("generate_number_parts", _))
    catenateWords.foreach(b.field("catenate_words", _))
    catenateNumbers.foreach(b.field("catenate_numbers", _))
    catenateAll.foreach(b.field("catenate_all", _))
    splitOnCaseChange.foreach(b.field("split_on_case_change", _))
    preserveOriginal.foreach(b.field("preserve_original", _))
    protectedWords.foreach(b.field("protected_words", _))
    protectedWordsPath.foreach(b.field("protected_words_path", _))
    splitOnNumerics.foreach(b.field("split_on_numerics", _))
    stemEnglishPossesive.foreach(b.field("stem_english_possessive", _))
    typeTable.foreach(b.field("type_table", _))
    typeTablePath.foreach(b.field("type_table_path", _))
    b
  }

  def generateWordParts(bool: Boolean): WordDelimiterTokenFilter     = copy(generateWordParts = bool.some)
  def generateNumberParts(bool: Boolean): WordDelimiterTokenFilter   = copy(generateNumberParts = bool.some)
  def catenateWords(bool: Boolean): WordDelimiterTokenFilter         = copy(catenateWords = bool.some)
  def catenateNumbers(bool: Boolean): WordDelimiterTokenFilter       = copy(catenateNumbers = bool.some)
  def catenateAll(bool: Boolean): WordDelimiterTokenFilter           = copy(catenateAll = bool.some)
  def splitOnCaseChange(bool: Boolean): WordDelimiterTokenFilter     = copy(splitOnCaseChange = bool.some)
  def preserveOriginal(bool: Boolean): WordDelimiterTokenFilter      = copy(preserveOriginal = bool.some)
  def protectedWords(words: String): WordDelimiterTokenFilter        = copy(protectedWords = words.some)
  def protectedWordsPath(path: String): WordDelimiterTokenFilter     = copy(protectedWordsPath = path.some)
  def splitOnNumerics(bool: Boolean): WordDelimiterTokenFilter       = copy(splitOnNumerics = bool.some)
  @deprecated("Use stemEnglishPossessive instead", "9.1.1")
  def stemEnglishPossesive(bool: Boolean): WordDelimiterTokenFilter  = stemEnglishPossessive(bool)
  def stemEnglishPossessive(bool: Boolean): WordDelimiterTokenFilter = copy(stemEnglishPossesive = bool.some)
  def typeTable(table: String): WordDelimiterTokenFilter             = copy(typeTable = table.some)
  def typeTablePath(path: String): WordDelimiterTokenFilter          = copy(typeTablePath = path.some)
}

case class ShingleTokenFilter(
    override val name: String,
    maxShingleSize: Option[Int] = None,
    minShingleSize: Option[Int] = None,
    outputUnigrams: Option[Boolean] = None,
    outputUnigramsIfNoShingles: Option[Boolean] = None,
    tokenSeparator: Option[String] = None,
    fillerToken: Option[String] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "shingle")
    maxShingleSize.foreach(b.field("max_shingle_size", _))
    minShingleSize.foreach(b.field("min_shingle_size", _))
    outputUnigrams.foreach(b.field("output_unigrams", _))
    outputUnigramsIfNoShingles.foreach(b.field("output_unigrams_if_no_shingles", _))
    tokenSeparator.foreach(b.field("token_separator", _))
    fillerToken.foreach(b.field("filler_token", _))
    b
  }

  def maxShingleSize(max: Int): ShingleTokenFilter               = copy(maxShingleSize = max.some)
  def minShingleSize(min: Int): ShingleTokenFilter               = copy(minShingleSize = min.some)
  def outputUnigrams(b: Boolean): ShingleTokenFilter             = copy(outputUnigrams = b.some)
  def outputUnigramsIfNoShingles(b: Boolean): ShingleTokenFilter = copy(outputUnigramsIfNoShingles = b.some)
  def tokenSeparator(sep: String): ShingleTokenFilter            = copy(tokenSeparator = sep.some)
  def fillerToken(filler: String): ShingleTokenFilter            = copy(fillerToken = filler.some)
}

sealed trait CompoundWordTokenFilterType {
  def name: String
}

case object HyphenationDecompounder extends CompoundWordTokenFilterType {
  val name = "hyphenation_decompounder"
}

case object DictionaryDecompounder extends CompoundWordTokenFilterType {
  val name = "dictionary_decompounder"
}

case class CompoundWordTokenFilter(
    override val name: String,
    `type`: CompoundWordTokenFilterType,
    wordList: Iterable[String] = Nil,
    wordListPath: Option[String] = None,
    hyphenationPatternsPath: Option[String] = None,
    minWordSize: Option[Int] = None,
    minSubwordSize: Option[Int] = None,
    maxSubwordSize: Option[Int] = None,
    onlyLongestMatch: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", `type`.name)
    if (wordList.nonEmpty)
      b.array("word_list", wordList.toArray)
    wordListPath.foreach(b.field("word_list_path", _))
    hyphenationPatternsPath.foreach(b.field("hyphenation_patterns_path", _))
    minWordSize.foreach(b.field("min_word_size", _))
    minSubwordSize.foreach(b.field("min_subword_size", _))
    maxSubwordSize.foreach(b.field("max_subword_size", _))
    onlyLongestMatch.foreach(b.field("only_longest_match", _))
    b
  }

  def wordList(wordList: Iterable[String]): CompoundWordTokenFilter  = copy(wordList = wordList)
  def wordList(word: String, rest: String*): CompoundWordTokenFilter = copy(wordList = word +: rest)
  def wordListPath(wordListPath: String): CompoundWordTokenFilter    =
    copy(wordListPath = wordListPath.some)

  def hyphenationPatternsPath(hyphenationPatternsPath: String): CompoundWordTokenFilter =
    copy(hyphenationPatternsPath = hyphenationPatternsPath.some)
  def minWordSize(minWordSize: Int): CompoundWordTokenFilter                            =
    copy(minWordSize = minWordSize.some)
  def minSubwordSize(minSubwordSize: Int): CompoundWordTokenFilter                      =
    copy(minSubwordSize = minSubwordSize.some)
  def maxSubwordSize(maxSubwordSize: Int): CompoundWordTokenFilter                      =
    copy(maxSubwordSize = maxSubwordSize.some)
  def onlyLongestMatch(onlyLongestMatch: Boolean): CompoundWordTokenFilter              =
    copy(onlyLongestMatch = onlyLongestMatch.some)
}

case class MultiplexerTokenFilter(
    override val name: String,
    filters: Seq[String] = Nil,
    preserveOriginal: Option[Boolean] = None
) extends TokenFilter {

  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "multiplexer")
    if (filters.nonEmpty)
      b.array("filters", filters.toArray)
    preserveOriginal.foreach(b.field("preserve_original", _))
    b
  }

  def filters(filters: Seq[String]): MultiplexerTokenFilter =
    copy(filters = filters)

  def preserveOriginal(preserveOriginal: Boolean): MultiplexerTokenFilter =
    copy(preserveOriginal = preserveOriginal.some)
}

case class ReverseTokenFilter(override val name: String) extends TokenFilter {
  override def build: XContentBuilder = {
    val b = XContentFactory.jsonBuilder()
    b.field("type", "reverse")
  }
}
