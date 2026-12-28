package org.simplemodeling.model.value

import scala.language.strictEquality
import java.net.URI
import java.nio.charset.StandardCharsets
import cats.data.NonEmptyVector
import io.circe.Json
import io.circe.parser.parse
import org.goldenport.Consequence
import org.goldenport.datatype.{I18nBrief, I18nDescription, I18nLabel, I18nSummary, I18nTitle, Identifier, Name, ObjectId, Slug}
import org.goldenport.record.Record
import org.goldenport.record.io.RecordDecoder
import org.scalacheck.Gen
import org.scalatest.GivenWhenThen
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import org.scalatestplus.scalacheck.ScalaCheckDrivenPropertyChecks
import org.simplemodeling.model.ModelHygieneFixtures

/*
 * @since   Dec. 22, 2025
 *  version Mar. 29, 2026
 *  version Sep. 28, 2026
 * @version Dec. 28, 2026
 * @author  ASAMI, Tomoharu
 */
final class SimpleObjectContentSpec extends AnyWordSpec
    with GivenWhenThen with Matchers with ScalaCheckDrivenPropertyChecks {
  "SimpleObjectContent composition" should {
    "return typed failures from direct and composed readers for malformed persisted values" in {
      Given("invalid identifier strings and a relative URI supplied as a typed value")
      val names = Record.data("name" -> "Snapshot", "code" -> "bad-code")
      val uri = URI.create("relative/asset")
      val supplied = ModelHygieneFixtures.content("owner", "body")
      val content = ModelValueEncoder.encodeC(supplied).toOption.get.asInstanceOf[Record]
      val item = Record.data("id" -> "bad-id", "simpleobject" -> content)
      val media = Record.data("images" -> Vector(item))
      val badurl = Record.data("url" -> uri)
      val composed = Record(content.fields.filterNot(_.key.equals("mediaAttributes")) ++
        Record.data("mediaAttributes" -> media).fields)
      val nestednames = Record(content.fields.filterNot(_.key.equals("nameAttributes")) ++
        Record.data("nameAttributes" -> names).fields)
      val nestedmedia = Record.data("images" -> Vector(
        Record.data("id" -> "ImageOne", "simpleobject" -> nestednames)))

      When("the persisted values are passed directly to the typed restoration APIs")
      val results = Vector(
        NameAttributes.fromRecordC(names), MediaAttributes.fromRecordC(badurl),
        MediaAttributes.fromRecordC(media), SimpleObjectContent.fromRecordC(composed),
        MediaAttributes.fromRecordC(nestedmedia)
      )

      Then("the readers return structured failures without letting validation exceptions escape")
      results.foreach(_ shouldBe a[Consequence.Failure[_]])
    }

    "restore complete recursive media content from external Record JSON" in {
      forAll(Gen.chooseNum(1, 8)) { count =>
        Given("full names, typed content and ordered media with nested content")
        val names = org.goldenport.value.NameAttributes(
          Name("Snapshot"), Some(I18nLabel("Label")), Some(I18nTitle("Title")),
          Some(Identifier("Code")), Some(NonEmptyVector.of(I18nLabel("First"), I18nLabel("Second"))),
          Slug.create("snapshot" + count).toOption)
        val url = URI.create("https://example.invalid/asset").toURL
        val content = ModelHygieneFixtures.content("owner", "body").copy(
          nameAttributes = names,
          descriptiveAttributes = org.goldenport.value.DescriptiveAttributes(
            headline = Some(I18nBrief("Headline")), brief = Some(I18nBrief("Brief")),
            summary = Some(I18nSummary("Summary")), description = Some(I18nDescription("Description")),
            lead = Some(I18nSummary("Lead")), `abstract` = Some(I18nSummary("Abstract")),
            remarks = Some(I18nSummary("Remarks")), tooltip = Some(I18nLabel("Tooltip"))
          ),
          contentAttributes = ContentAttributes(charset = Some(StandardCharsets.UTF_8)),
          mediaAttributes = MediaAttributes(Some(url), Vector.empty, Vector.empty, Vector.empty, Vector.empty)
        )
        val ids = Vector.tabulate(count)(index => ObjectId(Identifier("asset" + index)))
        val ordered = ids ++ ids.take(1)
        val supplied = content.copy(mediaAttributes = content.mediaAttributes.copy(
          images = ordered.map(Image(_, content)), audios = ordered.map(Audio(_, content)),
          videos = ordered.map(Video(_, content)), atathments = ordered.map(Attachment(_, content))
        ))

        When("the Model encoder and typed reader roundtrip the JSON and decode malformed scalar variants")
        val record = ModelValueEncoder.encodeC(supplied).toOption.get.asInstanceOf[Record]
        val json = record.toJsonString
        val decoder = new RecordDecoder()
        val restored = decoder.json(json).flatMap(SimpleObjectContent.fromRecordC)
        val cursor = parse(json).toOption.get.hcursor
        val leaf = cursor.downField("mediaAttributes").downField("images").downArray.downField("simpleobject")
        val malformed = Vector(
          leaf.downField("nameAttributes").downField("slug").withFocus(_ => Json.fromString("")).top.get,
          leaf.downField("contentAttributes").downField("charset").withFocus(_ => Json.fromString("invalid-charset")).top.get,
          leaf.downField("mediaAttributes").downField("url").withFocus(_ => Json.fromString("invalid-url")).top.get
        ).map(value => decoder.json(value.noSpaces).flatMap(SimpleObjectContent.fromRecordC))

        Then("all members, collection order and repeats survive and each malformed value fails decoding")
        restored.toOption.exists(_.equals(supplied)) shouldBe true
        malformed.foreach(_ shouldBe a[Consequence.Failure[_]])
      }
    }

    "delegate every attribute group through the same composed object" in {
      forAll(Gen.alphaStr) { text =>
        Given("a complete composed value with a variable content body")
        val supplied = ModelHygieneFixtures.content("owner", "body" + text)
        When("the value is read through its standard holder")
        val result = ModelHygieneFixtures.objectView(supplied)
        Then("all ten attribute groups retain their original instances")
        result.nameAttributes.eq(supplied.nameAttributes) shouldBe true
        result.descriptiveAttributes.eq(supplied.descriptiveAttributes) shouldBe true
        result.contentAttributes.eq(supplied.contentAttributes) shouldBe true
        result.lifecycleAttributes.eq(supplied.lifecycleAttributes) shouldBe true
        result.publicationAttributes.eq(supplied.publicationAttributes) shouldBe true
        result.securityAttributes.eq(supplied.securityAttributes) shouldBe true
        result.resourceAttributes.eq(supplied.resourceAttributes) shouldBe true
        result.auditAttributes.eq(supplied.auditAttributes) shouldBe true
        result.mediaAttributes.eq(supplied.mediaAttributes) shouldBe true
        result.contextualAttribute.eq(supplied.contextualAttribute) shouldBe true
      }
    }

    "keep unrelated metadata intact when content is replaced" in {
      Given("an original composed value and a replacement body")
      val supplied = ModelHygieneFixtures.content("owner", "original")
      val replacement = ContentAttributes(content = Some(ContentBody("replacement")))
      When("a new composed value replaces only content")
      val result = supplied.copy(contentAttributes = replacement)
      Then("the new body is visible and ownership and lifecycle metadata are retained")
      ModelHygieneFixtures.objectView(result).content.map(_.value) shouldBe Some("replacement")
      result.securityAttributes.eq(supplied.securityAttributes) shouldBe true
      result.lifecycleAttributes.eq(supplied.lifecycleAttributes) shouldBe true
      supplied.contentAttributes.content.map(_.value) shouldBe Some("original")
    }
  }
}
