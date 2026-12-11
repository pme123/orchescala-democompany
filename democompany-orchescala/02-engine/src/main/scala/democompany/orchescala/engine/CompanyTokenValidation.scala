package democompany.orchescala.engine

import orchescala.engine.auth.TokenValidation

/** How Bearer tokens are checked - by the gateway and by the worker apps (workers with roles need
  * verified tokens), per environment from the env:
  *
  * `TOKEN_ISSUER` (as in the tokens, e.g. `http://localhost:8182/auth/realms/democompany`): the
  * tokens are verified (signature, issuer, expiry); the keys from `TOKEN_JWKS_URL` (e.g. the IdP
  * inside the cluster), else from the issuer. `TOKEN_AUDIENCE`: the token must name one of them
  * (comma separated). Without `TOKEN_ISSUER` only their presence is checked. The gateway also reads
  * the older names `GATEWAY_TOKEN_*`.
  *
  * Tokens of several identity providers: `TOKEN_ISSUER` and `TOKEN_JWKS_URL` comma separated, in the
  * same order (an empty entry in `TOKEN_JWKS_URL`: the keys from that issuer) - a token of any of
  * them is accepted (e.g. the realm of an API gateway next to the own one).
  */
object CompanyTokenValidation:

  lazy val fromEnv: TokenValidation =
    list("ISSUER") match
      case Seq()       => TokenValidation.PresenceOnly
      case Seq(issuer) => jwt(issuer, list("JWKS_URL").headOption)
      case issuers     =>
        val jwksUrls = list("JWKS_URL", keepEmpty = true)
        TokenValidation.AnyOf(issuers.zipWithIndex.map: (issuer, i) =>
          jwt(issuer, jwksUrls.lift(i).filter(_.nonEmpty)))

  private def jwt(issuer: String, jwksUrl: Option[String]): TokenValidation.Jwt =
    TokenValidation.Jwt(issuer = issuer, jwksUrl = jwksUrl, audience = list("AUDIENCE"))

  private def list(name: String, keepEmpty: Boolean = false): Seq[String] =
    env(name).toSeq.flatMap(_.split(",", -1)).map(_.trim).filter(v => keepEmpty || v.nonEmpty)

  private def env(name: String): Option[String] =
    sys.env.get(s"TOKEN_$name").orElse(sys.env.get(s"GATEWAY_TOKEN_$name")).filter(_.nonEmpty)
end CompanyTokenValidation
