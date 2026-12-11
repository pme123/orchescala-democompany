package democompany.cards.domain
package orderCreditcard.v1.schema


enum CategoryType:
  case MainCard, AdditionalCard

object CategoryType:
  given ApiSchema[CategoryType]  = deriveEnumApiSchema
  given InOutCodec[CategoryType] = deriveEnumInOutCodec

  lazy val example = CategoryType.MainCard
end CategoryType
