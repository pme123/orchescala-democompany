package democompany.cards.domain
package orderCreditcard.v1.schema


enum CardCurrency:
  case CHF, EUR, USD

object CardCurrency:
  given ApiSchema[CardCurrency]  = deriveEnumApiSchema
  given InOutCodec[CardCurrency] = deriveEnumInOutCodec

  lazy val example = CardCurrency.CHF
end CardCurrency
