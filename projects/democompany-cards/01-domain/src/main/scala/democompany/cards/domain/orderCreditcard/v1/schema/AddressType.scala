package democompany.cards.domain
package orderCreditcard.v1.schema


enum AddressType:
  case Billing, Shipping

object AddressType:
  given ApiSchema[AddressType]  = deriveEnumApiSchema
  given InOutCodec[AddressType] = deriveEnumInOutCodec

  lazy val example = AddressType.Billing
end AddressType
