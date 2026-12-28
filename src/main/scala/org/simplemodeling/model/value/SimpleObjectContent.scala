package org.simplemodeling.model.value

import scala.language.strictEquality
import org.goldenport.Consequence
import org.goldenport.convert.ValueReader
import org.goldenport.record.Record
import org.goldenport.schema.XString
import org.simplemodeling.model.value.internal.ProjectionValueReaders

/*
 * @since   Aug.  1, 2025
 *  version Aug.  2, 2025
 *  version Mar. 29, 2026
 *  version May.  3, 2026
 *  version Aug.  2, 2025
 * @version Dec. 28, 2026
 * @author  ASAMI, Tomoharu
 */
case class SimpleObjectContent(
  nameAttributes: NameAttributes,
  descriptiveAttributes: DescriptiveAttributes,
  contentAttributes: ContentAttributes,
  lifecycleAttributes: LifecycleAttributes,
  publicationAttributes: PublicationAttributes,
  securityAttributes: SecurityAttributes,
  resourceAttributes: ResourceAttributes,
  auditAttributes: AuditAttributes,
  mediaAttributes: MediaAttributes,
  contextualAttribute: ContextualAttributes
) {
}

object SimpleObjectContent {
  given ValueReader[SimpleObjectContent] with {
    def readC(value: Any): Consequence[SimpleObjectContent] = value match {
      case content: SimpleObjectContent => Consequence.success(content)
      case record: Record => fromRecordC(record)
      case _ => Consequence.valueInvalid(value, XString)
    }
  }

  def fromRecordC(record: Record): Consequence[SimpleObjectContent] = Consequence.run {
    for {
      names <- _required[NameAttributes](record, "nameAttributes")
      description <- _required[DescriptiveAttributes](record, "descriptiveAttributes")
      content <- _required[ContentAttributes](record, "contentAttributes")
      lifecycle <- _required[LifecycleAttributes](record, "lifecycleAttributes")
      publication <- _required[PublicationAttributes](record, "publicationAttributes")
      security <- _required[SecurityAttributes](record, "securityAttributes")
      resource <- _required[ResourceAttributes](record, "resourceAttributes")
      audit <- _required[AuditAttributes](record, "auditAttributes")(using ProjectionValueReaders.auditAttributes)
      media <- _required[MediaAttributes](record, "mediaAttributes")
      context <- _required[ContextualAttributes](record, "contextualAttribute")(
        using ProjectionValueReaders.contextualAttributes)
    } yield SimpleObjectContent(names, description, content, lifecycle, publication,
      security, resource, audit, media, context)
  }

  private def _required[A](record: Record, key: String)(using ValueReader[A]): Consequence[A] =
    record.getAsC[A](key).flatMap(Consequence.successOrPropertyNotFound(key, _))

  trait Holder {
    protected def simple_Object_Content: SimpleObjectContent

    def nameAttributes: NameAttributes = simple_Object_Content.nameAttributes
    def descriptiveAttributes: DescriptiveAttributes = simple_Object_Content.descriptiveAttributes
    def contentAttributes: ContentAttributes = simple_Object_Content.contentAttributes
    def lifecycleAttributes: LifecycleAttributes = simple_Object_Content.lifecycleAttributes
    def publicationAttributes: PublicationAttributes = simple_Object_Content.publicationAttributes
    def securityAttributes: SecurityAttributes = simple_Object_Content.securityAttributes
    def resourceAttributes: ResourceAttributes = simple_Object_Content.resourceAttributes
    def auditAttributes: AuditAttributes = simple_Object_Content.auditAttributes
    def mediaAttributes: MediaAttributes = simple_Object_Content.mediaAttributes
    def contextualAttribute: ContextualAttributes = simple_Object_Content.contextualAttribute
  }
}
