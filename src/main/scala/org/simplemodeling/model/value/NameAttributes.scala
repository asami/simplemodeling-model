package org.simplemodeling.model.value

import scala.language.strictEquality
import cats.data.NonEmptyVector
import org.goldenport.datatype.{I18nLabel, I18nTitle, Identifier, Name, Slug}
import org.goldenport.convert.ValueReader
import org.goldenport.Consequence
import org.goldenport.record.Record
import org.goldenport.schema.XString

/*
 * @since   Aug.  1, 2025
 *  version Aug.  2, 2025
 *  version Dec. 30, 2025
 *  version Jan. 21, 2026
 *  version Mar. 29, 2026
 *  version Apr.  2, 2026
 *  version Apr.  3, 2026
 *  version Sep. 28, 2026
 * @version Dec. 28, 2026
 * @author  ASAMI, Tomoharu
 */
type NameAttributes = org.goldenport.value.NameAttributes

object NameAttributes {
  export org.goldenport.value.NameAttributes.BareHolder

  def simple(name: String): NameAttributes =
    org.goldenport.value.NameAttributes.simple(name)

  def simple(name: org.goldenport.datatype.Name): NameAttributes =
    org.goldenport.value.NameAttributes.simple(name)

  final case class Builder(
    nameAttributes: Option[NameAttributes] = None,
    name: Option[Name] = None,
    label: Option[I18nLabel] = None,
    title: Option[I18nTitle] = None
  ) {
    def withNameAttributes(p: NameAttributes): Builder = copy(nameAttributes = Some(p))
    def withName(p: Name): Builder = copy(name = Some(p))
    def withName(p: String): Builder = copy(name = Some(Name(p)))
    def withLabel(p: I18nLabel): Builder = copy(label = Some(p))
    def withTitle(p: I18nTitle): Builder = copy(title = Some(p))
    def withTitle(p: String): Builder = copy(title = Some(I18nTitle(p)))

    def build(): NameAttributes = {
      val base = nameAttributes.getOrElse(name.map(simple).getOrElse(simple(Name("unknown"))))
      val withlabel = label.fold(base)(x => base.copy(label = Some(x)))
      title.fold(withlabel)(x => withlabel.copy(title = Some(x)))
    }
  }

  object Builder {
    def apply(p: NameAttributes): Builder =
      Builder(nameAttributes = Some(p))
  }

  def fromRecordC(record: Record): Consequence[NameAttributes] = Consequence.run {
    for {
      name <- record.getAsC[Name]("name")
      label <- record.getAsC[I18nLabel]("label")
      title <- record.getAsC[I18nTitle]("title")
      code <- record.getAsC[Identifier]("code")(using _identifier_reader)
      slug <- record.getAny("slug") match {
        case None => Consequence.success(None)
        case Some(value: Slug) => Consequence.success(Some(value))
        case Some(value: String) => Slug.create(value).map(Some(_))
        case Some(value) => Consequence.valueInvalid(value, XString)
      }
      alias <- record.getAny("alias") match {
        case None => Consequence.success(None)
        case Some(value) => record.getVector("alias") match {
          case Some(values) if values.nonEmpty =>
            Consequence.zipN(values.map(summon[ValueReader[I18nLabel]].readC))
              .map(labels => NonEmptyVector.fromVector(labels.toVector))
          case _ => Consequence.valueInvalid(value, XString)
        }
      }
    } yield Builder(name = name, label = label, title = title).build()
      .copy(code = code, alias = alias, slug = slug)
  }

  private[value] val _identifier_reader: ValueReader[Identifier] = new ValueReader[Identifier] {
    def readC(value: Any): Consequence[Identifier] = value match {
      case id: Identifier => Consequence.success(id)
      case text: String => Identifier.parse(text)
      case _ => Consequence.valueInvalid(value, XString)
    }
  }

  trait Holder {
    def nameAttributes: NameAttributes

    protected def name_Attributes: NameAttributes = nameAttributes

    def name = nameAttributes.name
    def label = nameAttributes.label
  }
}

given ValueReader[NameAttributes] =
  new ValueReader[NameAttributes] {
    def readC(v: Any): Consequence[NameAttributes] = v match {
      case m: org.goldenport.value.NameAttributes => Consequence.success(m)
      case m: Record => NameAttributes.fromRecordC(m)
      case m: Name => Consequence.success(NameAttributes.simple(m))
      case m: String => Consequence.success(NameAttributes.simple(m))
      case _ => Consequence.valueInvalid(v, XString)
    }
  }
