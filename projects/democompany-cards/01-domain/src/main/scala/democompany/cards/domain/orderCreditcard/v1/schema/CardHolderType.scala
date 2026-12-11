package democompany.cards.domain
package orderCreditcard.v1.schema


enum CardHolderType:
  case Domicile, Additional

object CardHolderType:
  given ApiSchema[CardHolderType]  = deriveEnumApiSchema
  given InOutCodec[CardHolderType] = deriveEnumInOutCodec

  lazy val example = CardHolderType.Domicile
end CardHolderType
