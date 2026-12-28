package org.simplemodeling.model.value

import scala.language.strictEquality
import java.net.URL
import org.goldenport.Consequence
import org.goldenport.convert.ValueReader
import org.goldenport.datatype.{Identifier, ObjectId}
import org.goldenport.record.Record
import org.goldenport.schema.XString

/*
 * @since   Aug.  2, 2025
 *  version Mar. 29, 2026
 *  version Apr.  2, 2026
 * @version Dec. 28, 2026
 * @author  ASAMI, Tomoharu
 */
case class MediaAttributes(
  url: Option[URL],
  images: Vector[Image],
  audios: Vector[Audio],
  videos: Vector[Video],
  atathments: Vector[Attachment]
)

object MediaAttributes {
  given ValueReader[MediaAttributes] with {
    def readC(value: Any): Consequence[MediaAttributes] = value match {
      case media: MediaAttributes => Consequence.success(media)
      case record: Record => fromRecordC(record)
      case _ => Consequence.valueInvalid(value, XString)
    }
  }

  def fromRecordC(record: Record): Consequence[MediaAttributes] = Consequence.run {
    for {
      url <- record.getAsC[URL]("url")
      images <- _read_items(record, "images", Image.apply)
      audios <- _read_items(record, "audios", Audio.apply)
      videos <- _read_items(record, "videos", Video.apply)
      attachments <- _read_items(record, "attachments", Attachment.apply)
    } yield MediaAttributes(url, images, audios, videos, attachments)
  }

  private def _read_items[A](
    record: Record,
    key: String,
    create: (ObjectId, SimpleObjectContent) => A
  ): Consequence[Vector[A]] =
    record.getAny(key) match {
      case None => Consequence.success(Vector.empty)
      case Some(value) => record.getVector(key) match {
        case Some(values) => Consequence.zipN(values.map {
          case item: Record =>
            for {
              id <- item.getAsC[Identifier]("id")(using NameAttributes._identifier_reader).flatMap(
                Consequence.successOrPropertyNotFound("id", _))
              content <- item.getAsC[SimpleObjectContent]("simpleobject").flatMap(
                Consequence.successOrPropertyNotFound("simpleobject", _))
            } yield create(ObjectId(id), content)
          case invalid => Consequence.valueInvalid(invalid, XString)
        }).map(_.toVector)
        case None => Consequence.valueInvalid(value, XString)
      }
    }

  trait Holder {
    def mediaAttributes: MediaAttributes

    protected def media_Attributes: MediaAttributes = mediaAttributes
  }
}
