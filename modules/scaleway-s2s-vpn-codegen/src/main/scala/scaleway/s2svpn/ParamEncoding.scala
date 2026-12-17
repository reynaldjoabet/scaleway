/**
 * Site-to-Site VPN
 * Scaleway Site-to-Site VPN connects your infrastructure (on-premise, in a private cloud, or in another public cloud) to your Scaleway VPC with IPsec.  Site-to-Site VPN establishes a private & encrypted tunnel over the public internet using IPsec. It allows your remote infrastructure to securely reach resources hosted in your Scaleway Private Networks without requiring dedicated physical links. This managed solution ensures confidentiality and integrity of through traffic, with a deployment that is simple and cost-effective, even across geographically distributed infrastructure.  You can establish one or multiple VPN tunnels depending on your needs, and take advantage of dynamic routing with BGP to ensure high availability and flexibility across your infrastructure.  Once connection is established with your VPC, Site-to-Site VPN allows you to control BGP route propagation: you can fine-tune which IPv4 or IPv6 prefixes are allowed to flow.   <Message type=\"note\"> This product is currently in [Public Beta](https://www.scaleway.com/en/betas/). </Message>   ## Concepts  ### VPN Gateway  A VPN gateway is a managed resource that serves IPsec tunnels between your external infrastructure and your Scaleway VPC. Each connection within the gateway represents an IPsec tunnel established over the public internet. A single VPN gateway can host multiple connections.  ### Customer Gateway  A customer gateway is a logical resource that represents your on-premises network device. It acts as the endpoint of the IPsec tunnel established with the Scaleway VPN gateway. Each customer gateway can be configured with one public IPv4 address, one public IPv6 address, and the ASN of the BGP router used to establish the BGP session over the IPsec tunnel.  This resource is required to define the remote side of the VPN tunnel. Its information will be used during the setup of the connection.  ### Connection  A connection represents the bridge between your VPN gateway and your customer gateway. One connection can support up to two IPsec tunnels: one over IPv4 and one over IPv6. This allows for a highly available tunnel configuration, provided that both the VPN gateway and the customer gateway have configured public IP addresses through Scaleway resources, using the correct IP version on both ends.     ## Quickstart  1. Configure your environment variables.     <Message type=\"note\">    This is an optional step that seeks to simplify your usage of the Site-to-Site VPN API.    </Message>     ```bash    export SCW_SECRET_KEY=\"<API secret key>\"    export SCW_DEFAULT_REGION=\"<Scaleway default region>\"    export SCW_PROJECT_ID=\"<Scaleway Project ID>\"    ```  2. **Choose a VPN gateway type**: VPN gateways come in different shapes, sizes, and pricing. When you create your VPN gateway, you need to specify the required gateway type in the request. Use the following call to get a list of available VPN gateway offer types and their details:      ```bash     curl -X GET \\         -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\         -H \"Content-Type: application/json\" \\         \"https://api.scaleway.com/s2s-vpn/v1alpha1/regions/$SCW_DEFAULT_REGION/vpn-gateway-types\"     ```  3. **Create a VPN gateway**: run the following command to create a VPN Gateway. You can customize the details in the payload to your needs, using the table below to help.     ```bash    curl -X POST \\      -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\      -H \"Content-Type: application/json\" \\      \"https://api.scaleway.com/s2s-vpn/v1alpha1/regions/$SCW_DEFAULT_REGION/vpn-gateways\" \\      -d '{        \"project_id\": \"'\"$SCW_PROJECT_ID\"'\",        \"name\": \"My New Gateway\",        \"tags\": [\"test\", \"another tag\"],        \"gateway_type\": \"VGW-S\",        \"private_network_id\": \"00cfd222-2402-4598-9438-b12b995e9e80\"      }'    ```     | Parameter          | Description                                         | Valid values OR Example                   |    | ------------------ | --------------------------------------------------- | ----------------------------------------- |    | project_id         | ID of project                                       | `any valid project UUID`                  |    | name               | Name for VPN Gateway                                | `desired name for VPN Gateway`            |    | tags               | Tags for VPN Gateway                                | `a list of tags`                          |    | gateway_type       | Offer type for VPN Gateway                          | `any valid offer type string, e.g. VGW-S` |    | private_network_id | ID of a Private Network (cannot be detach later)    | `any valid private network UUID`          |  4. **Get a list of your VPN gateways**: run the following command to get a list of all the VPN gateways in your account, with their details:     ```bash    curl -X GET \\      -H \"Content-Type: application/json\" \\      -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\      \"https://api.scaleway.com/s2s-vpn/v1alpha1/regions/$SCW_DEFAULT_REGION/vpn-gateways\"    ```  5. **Create a customer gateway**: run the following command to create a customer gateway. You can customize the details in the payload to your needs, using the table below to help.     ```bash    curl -X POST \\      -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\      -H \"Content-Type: application/json\" \\      \"https://api.scaleway.com/s2s-vpn/v1alpha1/regions/$SCW_DEFAULT_REGION/customer-gateways\" \\      -d '{        \"project_id\": \"'\"$SCW_PROJECT_ID\"'\",        \"name\": \"My Device\",        \"tags\": [\"test\", \"another tag\"],        \"ipv4_public\": \"51.158.0.1\",        \"asn\": \"11111\"      }'    ```     | Parameter   | Description                     | Valid values OR Example                       |    | ----------- | ------------------------------- | --------------------------------------------- |    | project_id  | ID of project                   | `any valid project UUID`                      |    | name        | Name for Customer Gateway       | `desired name for Connection`                 |    | tags        | Tags for Customer Gateway       | `a list of tags`                              |    | ipv4_public | Public IPv4 of Customer Gateway | `any valid public ipv4 ip`                    |    | asn         | BGP ASN of Customer Gateway     | `any valid asn except reserved scw ASN 12876` |  6. **Create a routing policy**: A routing policy is required for each traffic type (IPv4 and/or IPv6) to be supported over the connection.     ```bash    curl -X POST \\      -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\      -H \"Content-Type: application/json\" \\      \"https://api.scaleway.com/s2s-vpn/v1alpha1/regions/$SCW_DEFAULT_REGION/routing-policies\" \\      -d '{        \"project_id\": \"'\"$SCW_PROJECT_ID\"'\",        \"name\": \"my-rp-v4\",        \"tags\": [\"test\", \"another tag\"],        \"is_ipv6\": false,        \"prefix_filter_in\": [          \"10.0.0.0/8\"        ],        \"prefix_filter_out\": [          \"172.16.12.0/24\"        ]      }'    ```     | Parameter           | Description                                                                               | Valid values OR Example        |    | ------------------- | ----------------------------------------------------------------------------------------- | ------------------------------ |    | project_id          | ID of Project                                                                             | `any valid project UUID`       |    | name                | Name for routing policy                                                                   | `desired name for Connection`  |    | tags                | Tags for routing policy                                                                   | `a list of tags`               |    | is_ipv6             | Whether routing policy should be IPv6 or IPv4                                             | `true or false`                |    | prefix_filter_in    | IP prefixes to accept from the customer gateway (ranges of route announcements to accept) | `a list of IP subnets`         |    | prefix_filter_out   | IP prefixes to advertise to the customer gateway (ranges of routes to advertise)          | `a list of IP subnets`         |  7. **Create a connection between a VPN gateway and a customer gateway**: When your VPN gateway has been provisioned and has **active** status, you must create a connection.     ```bash    curl -X POST \\      -H \"Content-Type: application/json\" \\      -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\      \"https://api.scaleway.com/s2s-vpn/v1alpha1/regions/$SCW_DEFAULT_REGION/connections\" \\      -d '{        \"project_id\": \"'\"$SCW_PROJECT_ID\"'\",        \"name\": \"My New Connection\",        \"tags\": [\"test\", \"another tag\"],        \"vpn_gateway_id\": \"ec5b8281-0c4f-49ea-a8fd-bd37554f5896\",        \"customer_gateway_id\": \"beba6285-b502-4579-82d6-2815fb1ef1f1\",        \"ikev2_ciphers\": [{\"encryption\": \"aes256\", \"integrity\": \"sha256\", \"dh_group\": \"curve25519\"}],        \"esp_ciphers\": [{\"encryption\": \"aes256gcm\", \"dh_group\": \"curve25519\"}],        \"bgp_config_ipv4\": {          \"routing_policy_id\": \"3fe0612d-6d61-41a8-87f4-243900e07616\"        }      }'    ```     | Parameter           | Description                                                              | Valid values OR Example                   |    | ------------------- | ------------------------------------------------------------------------ | ----------------------------------------- |    | project_id          | ID of project                                                            | `any valid project UUID`                  |    | name                | Name for Connection                                                      | `desired name for Connection`             |    | tags                | Tags for Connection                                                      | `a list of tags`                          |    | vpn_gateway_id      | ID of a VPN Gateway                                                      | `any valid VPN Gateway UUID`              |    | customer_gateway_id | ID of a Customer Gateway                                                 | `any valid Customer Gateway UUID`         |    | routing_policy_id   | ID of a Routing Policy (same parameter available for bgp_config_ipv6)    | `any valid Routing Policy UUID`           |     Refer to the [documentation](https://www.scaleway.com/en/docs/site-to-site-vpn/) for help with these steps if necessary.  7. **Configure your customer gateway device**: Configure your real physical or software-based networking device, located on the remote network you want to connect to your Scaleway VPC. It is the physical device represented by your customer gateway. To successfully configure the device, you will need the public IP address(es) of the VPN gateway, the Scaleway ASN (12876) and the pre-shared key of the connection.  8. **Enable route propagation**: Enable route propagation to prompt the two gateways to initiate BGP sessions and share routing information. This is the final step in allowing traffic to flow across the Site-to-Site VPN connection. Ensure that you replace `{connection-id}` in the URL with the ID of the connection on which you want to enable route propagation.     ```bash    curl -X POST \\      -H \"Content-Type: application/json\" \\      -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\      \"https://api.scaleway.com/s2s-vpn/v1alpha1/regions/$SCW_DEFAULT_REGION/connections/{connection-id}/enable-route-propagation\"    ```  9. **Delete your VPN gateway**: run the following command to delete a VPN gateway when you no longer need it. Ensure that you replace `{vpn-gateway-id}` in the URL with the ID of the VPN gateway you want to delete.     ```bash    curl -X DELETE \\      -H \"Content-Type: application/json\" \\      -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\      \"https://api.scaleway.com/s2s-vpn/v1alpha1/regions/$SCW_DEFAULT_REGION/vpn-gateways/{vpn-gateway-id}\"    ```   <Message type=\"requirement\">  - You have a [Scaleway account](https://console.scaleway.com/) - You have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page - You have [installed `curl`](https://curl.se/download.html)   </Message>     ### Regions  The Scaleway Site-to-Site VPN is a **regional** API, meaning that each call must specify in its path parameters the Region for the resources concerned by the call.  The following Regions are available for Site-to-Site VPN:  | Name      | API ID                | |-----------|-----------------------| | Paris     | `fr-par` | | Milan     | `it-mil` | | Amsterdam | `nl-ams` | | Warsaw    | `pl-waw` |  ## Going further  For more help using Scaleway Site-to-Site VPN, check out the following resources:  - Our [main documentation](https://www.scaleway.com/en/docs/site-to-site-vpn/) - The `#virtual-private-cloud` channel on our [Slack Community](https://www.scaleway.com/en/docs/tutorials/scaleway-slack-community/).
 *
 * The version of the OpenAPI document: v1alpha1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.s2svpn

import scala.quoted.*
import sttp.model.Uri.QuerySegment
import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec

/** Serializes operation parameters. The encoding is derived at compile time from the
  * parameter's type and checked against its location and style; every problem is
  * reported at once, with the path to the field that has it. Styles and `explode`
  * must be literals, as the generated code passes them.
  */
object ParamEncoding:
  inline def query[T](
      inline name: String, value: T, inline style: ParamStyle, inline explode: Boolean,
      inline allowReserved: Boolean = false): Seq[QuerySegment] =
    ${ ParamDerivation.queryImpl[T]('name, 'value, 'style, 'explode, 'allowReserved) }

  /** Parameters with `content: application/json`: the value as JSON, in any location; an
    * optional one left at `None` is not sent. With `stringNumbers` its numbers are JSON strings
    * (`type: string, format: decimal`), which their Scala type does not say.
    */
  inline def queryJson[T](inline name: String, value: T, inline stringNumbers: Boolean = false): Seq[QuerySegment] =
    ${ ParamDerivation.queryJsonImpl[T]('name, 'value, 'stringNumbers) }

  inline def headerJson[T](inline name: String, value: T, inline stringNumbers: Boolean = false): Map[String, String] =
    ${ ParamDerivation.headerJsonImpl[T]('name, 'value, 'stringNumbers) }

  inline def pathJson[T](value: T, inline stringNumbers: Boolean = false): String =
    ${ ParamDerivation.pathJsonImpl[T]('value, 'stringNumbers) }

  inline def cookieJson[T](inline name: String, value: T, inline stringNumbers: Boolean = false): Seq[(String, String)] =
    ${ ParamDerivation.cookieJsonImpl[T]('name, 'value, 'stringNumbers) }

  /** A field of an application/x-www-form-urlencoded body, percent-encoded as in a query: a
    * delimiter between items is not, so it differs from one in an item.
    */
  inline def urlencoded[T](inline name: String, value: T, inline style: ParamStyle, inline explode: Boolean): Seq[QuerySegment] =
    ${ ParamDerivation.urlencodedImpl[T]('name, 'value, 'style, 'explode) }

  /** A field of a multipart body: the name and text of each part. */
  inline def multipart[T](inline name: String, value: T, inline style: ParamStyle, inline explode: Boolean): Seq[(String, String)] =
    ${ ParamDerivation.multipartImpl[T]('name, 'value, 'style, 'explode) }

  /** A value as JSON, e.g. an object part of a multipart body; `None` is `null`. */
  inline def json[T](value: T, inline stringNumbers: Boolean = false): String =
    ${ ParamDerivation.jsonImpl[T]('value, 'stringNumbers) }

  /** A JSON request body whose schema allows null, as bytes; `None` is `null`. */
  inline def nullableJsonBody[T](value: T, inline stringNumbers: Boolean = false): sttp.client4.ByteArrayBody =
    ${ ParamDerivation.nullableJsonBodyImpl[T]('value, 'stringNumbers) }

  inline def header[T](inline name: String, value: T, inline explode: Boolean): Map[String, String] =
    ${ ParamDerivation.headerImpl[T]('name, 'value, 'explode) }

  inline def path[T](inline name: String, value: T, inline style: ParamStyle, inline explode: Boolean): String =
    ${ ParamDerivation.pathImpl[T]('name, 'value, 'style, 'explode) }

  /** The request URL: the base URL, parsed once by the API, then path segments that are already
    * percent-encoded (the generator encodes the spec's literal text, `path` the parameter values).
    */
  def url(base: sttp.model.Uri, segments: String*): sttp.model.Uri =
    base.addPathSegments(segments.map(sttp.model.Uri.Segment(_, identity)))

  inline def cookie[T](inline name: String, value: T, inline explode: Boolean): Seq[(String, String)] =
    ${ ParamDerivation.cookieImpl[T]('name, 'value, 'explode) }

object ParamDerivation:

  /** One problem, with the path to the field that has it. Collected, reported once. */
  final case class DerivationError(path: List[String], tpe: String, message: String, hint: Option[String])

  /** What derivation found, statically. `Custom` is a type sent by the user's ParamEncoder,
    * whose output is only known at run time. `Invalid` stands in for a part that failed, so
    * the style check can still run over the rest and report everything in one go.
    */
  enum Shape(name: TypeName) derives CanEqual:
    case Scalar(t: TypeName)                                extends Shape(t)
    case Items(t: TypeName)                                 extends Shape(t)
    case ObjectItems(t: TypeName, item: Shape)              extends Shape(t)
    case Custom(t: TypeName)                                extends Shape(t)
    case MapOf(t: TypeName, value: Shape)                   extends Shape(t)
    case Fields(t: TypeName, fields: List[(String, Shape)]) extends Shape(t)
    case OneOf(t: TypeName, members: List[Shape])          extends Shape(t)
    case Invalid                                            extends Shape(TypeName("?"))
    def tpe: String = name.value

  /** A type's printed name, only needed for an error message: printed on first use. */
  final class TypeName(show: => String):
    lazy val value: String = show

  /** Builds the code that encodes a value. It is called inside the splice that has the value,
    * e.g. the `v` of a generated `case Some(v)`, and must build its quotes with that splice's
    * `Quotes`, not with the one the encoder was derived under: an expression may only be used
    * within the scope it was created in (`-Xcheck-macros` reports a ScopeException otherwise).
    */
  type Encode[R] = Quotes ?=> Expr[Any] => Expr[R]

  final class DerivedEncoder(
      val shape: Shape,
      val encode: Encode[ParamValue],
      val encodeSingle: Option[Encode[String]]
  )

  /** `obj.field` for a case class field, built with the `Quotes` of the splice that `obj`
    * belongs to. The field is looked up among the case fields, as Select.unique fails on a name
    * that is overloaded too (a field called `equals`).
    */
  private def selectField(obj: Expr[Any], field: String)(using scope: Quotes): Expr[Any] =
    import scope.reflect.*
    val term = obj.asTerm
    Select(term, term.tpe.widen.dealias.typeSymbol.caseFields.find(_.name == field).get).asExpr

  /** Shared by every location: derive, check, report, then hand the value to `serialize`. */
  private def deriveAndSerialize[T: Type, R: Type](name: Expr[String], value: Expr[T], location: String, detail: String,
      check: (Shape, List[String]) => List[DerivationError])(serialize: Expr[ParamValue] => Expr[R])(using Quotes): Expr[R] =
    import quotes.reflect.*
    val paramName = name.value.getOrElse("<parameter>")
    val derivation = EncoderDerivation()
    val encoder    = derivation.deriveEncoder[T](paramName)
    val errs       = derivation.errors ++ check(encoder.shape, List(paramName))
    if errs.nonEmpty then report.errorAndAbort(describe(s"$location `$paramName` ($detail)", derivation.showType[T], errs))
    serialize(encoder.encode(value))

  def queryImpl[T: Type](name: Expr[String], value: Expr[T], style: Expr[ParamStyle], explode: Expr[Boolean],
      allowReserved: Expr[Boolean])(using Quotes): Expr[Seq[QuerySegment]] =
    val s        = allowedStyle(style, ParamStyle.inQuery, "query parameter", name)
    val exploded = explode.valueOrAbort
    deriveAndSerialize[T, Seq[QuerySegment]](name, value, "query parameter", s"style=${s.specName}, explode=$exploded",
      checkQueryShape(_, s, exploded, _))(v => '{ ParamSerializer.query($name, $v, $style, $explode, $allowReserved) })

  def urlencodedImpl[T: Type](name: Expr[String], value: Expr[T], style: Expr[ParamStyle], explode: Expr[Boolean])(
      using Quotes): Expr[Seq[QuerySegment]] =
    val s        = allowedStyle(style, ParamStyle.inFormField, "form field", name)
    val exploded = explode.valueOrAbort
    deriveAndSerialize[T, Seq[QuerySegment]](name, value, "form field", s"style=${s.specName}, explode=$exploded",
      checkQueryShape(_, s, exploded, _))(v => '{ ParamSerializer.query($name, $v, $style, $explode) })

  def multipartImpl[T: Type](name: Expr[String], value: Expr[T], style: Expr[ParamStyle], explode: Expr[Boolean])(
      using Quotes): Expr[Seq[(String, String)]] =
    val s        = allowedStyle(style, ParamStyle.inFormField, "form field", name)
    val exploded = explode.valueOrAbort
    deriveAndSerialize[T, Seq[(String, String)]](name, value, "form field", s"style=${s.specName}, explode=$exploded",
      checkQueryShape(_, s, exploded, _))(v => '{ ParamSerializer.multipart($name, $v, $style, $explode) })

  /** The codec for `T`: one in scope (a model's companion, JsonSupport) or else derived here. */
  private def codecFor[T: Type](stringNumbers: Boolean)(using Quotes): Expr[JsonValueCodec[T]] =
    if stringNumbers then '{ JsonSupport.deriveStringNumbersCodec[T] }
    else Expr.summon[JsonValueCodec[T]].getOrElse('{ import JsonSupport.given; JsonSupport.deriveJsonCodec[T] })

  def jsonImpl[T: Type](value: Expr[T], stringNumbers: Expr[Boolean])(using Quotes): Expr[String] =
    Type.of[T] match
      // jsoniter writes nothing at all for a None that is not in a field or an array
      case '[Option[e]] => '{ ${ value.asExprOf[Option[e]] }.fold("null")(v => ${ jsonImpl[e]('v, stringNumbers) }) }
      case _            => '{ ParamSerializer.json($value)(using ${ codecFor[T](stringNumbers.valueOrAbort) }) }

  def nullableJsonBodyImpl[T: Type](value: Expr[T], stringNumbers: Expr[Boolean])(using Quotes): Expr[sttp.client4.ByteArrayBody] =
    Type.of[T] match
      case '[Option[e]] =>
        // jsoniter writes nothing at all for a None that is not in a field or an array
        '{
          ${ value.asExprOf[Option[e]] }.fold(
            sttp.client4.ByteArrayBody("null".getBytes(java.nio.charset.StandardCharsets.US_ASCII), sttp.model.MediaType.ApplicationJson)
          )(v => ${ nullableJsonBodyImpl[e]('v, stringNumbers) })
        }
      case _ => '{ Helpers.jsonBody($value)(using ${ codecFor[T](stringNumbers.valueOrAbort) }) }

  /** The value of a `content: application/json` parameter as JSON, `None` for an unset option. A
    * required parameter whose schema allows null is passed as `Some(value)`: its `None` is the
    * JSON `null`.
    */
  private def jsonContent[T: Type](value: Expr[T], stringNumbers: Boolean, asciiOnly: Boolean)(using Quotes): Expr[Option[String]] =
    def write[A: Type](v: Expr[A])(using Quotes): Expr[String] =
      Type.of[A] match
        // jsoniter writes nothing at all for a None that is not in a field or an array
        case '[Option[e]] => '{ ${ v.asExprOf[Option[e]] }.fold("null")(x => ${ write[e]('x) }) }
        case _ if asciiOnly => '{ ParamSerializer.asciiJson($v)(using ${ codecFor[A](stringNumbers) }) }
        case _              => '{ ParamSerializer.json($v)(using ${ codecFor[A](stringNumbers) }) }
    Type.of[T] match
      case '[Option[e]] => '{ ${ value.asExprOf[Option[e]] }.map(v => ${ write[e]('v) }) }
      case _            => '{ Some(${ write[T](value) }) }

  def queryJsonImpl[T: Type](name: Expr[String], value: Expr[T], stringNumbers: Expr[Boolean])(using Quotes): Expr[Seq[QuerySegment]] =
    '{ ParamSerializer.queryJson($name, ${ jsonContent(value, stringNumbers.valueOrAbort, asciiOnly = false) }) }

  def headerJsonImpl[T: Type](name: Expr[String], value: Expr[T], stringNumbers: Expr[Boolean])(using Quotes): Expr[Map[String, String]] =
    '{ ParamSerializer.headerJson($name, ${ jsonContent(value, stringNumbers.valueOrAbort, asciiOnly = true) }) }

  def pathJsonImpl[T: Type](value: Expr[T], stringNumbers: Expr[Boolean])(using Quotes): Expr[String] =
    '{ ParamSerializer.pathJson(${ jsonContent(value, stringNumbers.valueOrAbort, asciiOnly = false) }) }

  def cookieJsonImpl[T: Type](name: Expr[String], value: Expr[T], stringNumbers: Expr[Boolean])(using Quotes): Expr[Seq[(String, String)]] =
    '{ ParamSerializer.cookieJson($name, ${ jsonContent(value, stringNumbers.valueOrAbort, asciiOnly = false) }) }

  def headerImpl[T: Type](name: Expr[String], value: Expr[T], explode: Expr[Boolean])(using Quotes): Expr[Map[String, String]] =
    deriveAndSerialize[T, Map[String, String]](name, value, "header", s"style=simple, explode=${explode.valueOrAbort}",
      checkFlat(_, ParamStyle.SIMPLE, _))(v => '{ ParamSerializer.header($name, $v, $explode) })

  def pathImpl[T: Type](name: Expr[String], value: Expr[T], style: Expr[ParamStyle], explode: Expr[Boolean])(using Quotes): Expr[String] =
    val s = allowedStyle(style, ParamStyle.inPath, "path parameter", name)
    deriveAndSerialize[T, String](name, value, "path parameter", s"style=${s.specName}, explode=${explode.valueOrAbort}",
      checkFlat(_, s, _))(v => '{ ParamSerializer.path($name, $v, $style, $explode) })

  def cookieImpl[T: Type](name: Expr[String], value: Expr[T], explode: Expr[Boolean])(using Quotes): Expr[Seq[(String, String)]] =
    val exploded = explode.valueOrAbort
    deriveAndSerialize[T, Seq[(String, String)]](name, value, "cookie", s"style=form, explode=$exploded",
      checkFlat(_, ParamStyle.FORM, _))(v => '{ ParamSerializer.cookie($name, $v, $explode) })

  // the style a call is written with, read at compile time
  private given FromExpr[ParamStyle] with
    def unapply(e: Expr[ParamStyle])(using Quotes): Option[ParamStyle] = e match
      case '{ ParamStyle.MATRIX }         => Some(ParamStyle.MATRIX)
      case '{ ParamStyle.LABEL }          => Some(ParamStyle.LABEL)
      case '{ ParamStyle.FORM }           => Some(ParamStyle.FORM)
      case '{ ParamStyle.SIMPLE }         => Some(ParamStyle.SIMPLE)
      case '{ ParamStyle.SPACEDELIMITED } => Some(ParamStyle.SPACEDELIMITED)
      case '{ ParamStyle.PIPEDELIMITED }  => Some(ParamStyle.PIPEDELIMITED)
      case '{ ParamStyle.DEEPOBJECT }     => Some(ParamStyle.DEEPOBJECT)
      case _                              => None

  /** The style a call is written with, if the location allows it (OpenAPI 3.1, Style Values):
    * a compile error that names the parameter and the styles it may use otherwise.
    */
  private def allowedStyle(style: Expr[ParamStyle], allowed: Seq[ParamStyle], location: String, name: Expr[String])(
      using Quotes): ParamStyle =
    val s = style.valueOrAbort
    if !allowed.contains(s) then
      quotes.reflect.report.errorAndAbort(
        s"$location `${name.value.getOrElse("<parameter>")}`: style=${s.specName} is not allowed there; " +
          s"OpenAPI allows ${allowed.map(_.specName).mkString(", ")}")
    s

  private def describe(what: String, tpe: String, errs: List[DerivationError]): String =
    val lines = errs.map { e =>
      s"  - ${e.path.mkString(".")}: ${e.tpe}\n      ${e.message}" + e.hint.fold("")(h => s"\n      hint: $h")
    }
    s"Cannot serialize $what of type $tpe:\n${lines.mkString("\n")}"

  // ---- style rules, checked against the static shape ------------------------------
  import Shape.*

  private def styleError(p: List[String], s: Shape, msg: String, hint: String = null) = List(DerivationError(p, s.tpe, msg, Option(hint)))

  private def isSingle(s: Shape) = s match
    case Scalar(_) | Custom(_) | Invalid => true
    case _                               => false

  /** OpenAPI defines styles for one level of nesting only (RFC 6570's explode): an array or
    * object inside another is implementation-defined, and relying on it is NOT RECOMMENDED.
    */
  private val implementationDefined = "OpenAPI leaves its format implementation-defined"

  /** An object whose fields must all be single values. */
  private def checkFlatFields(path: List[String], fs: List[(String, Shape)], style: ParamStyle): List[DerivationError] = fs.flatMap {
    case (_, s) if isSingle(s) => Nil
    case (k, s) => styleError(path :+ k, s, s"an array or object field in style=${style.specName}: $implementationDefined",
      "send the parameter with content: application/json, or give a ParamEncoder for this field's type")
  }

  private def noArrayOfObjects(shape: Shape, style: ParamStyle, path: List[String]): List[DerivationError] =
    styleError(path, shape, s"an array of objects in style=${style.specName}: $implementationDefined",
      "send the parameter with content: application/json, or give a ParamEncoder for the item type")

  /** Locations whose styles take a value, an array, or a flat object (path, header). */
  private def checkFlat(shape: Shape, style: ParamStyle, path: List[String]): List[DerivationError] = shape match
    case Fields(_, fs)     => checkFlatFields(path, fs, style)
    case ObjectItems(_, _) => noArrayOfObjects(shape, style, path)
    case OneOf(_, members) => members.flatMap(checkFlat(_, style, path))
    case _                 => Nil

  /** Whether a value of this shape can be written in a query style, for query parameters and form
    * fields (allowedStyle has rejected any other style). With explode=true, style=form puts each
    * property under its own name and repeats it for array items; deepObject brackets nested
    * objects and indexes arrays, and form uses the same brackets for a nested object.
    */
  private def checkQueryShape(shape: Shape, style: ParamStyle, explode: Boolean, path: List[String]): List[DerivationError] =
    import ParamStyle.*
    (style, shape) match
      case (_, Custom(_) | Invalid)                            => Nil
      // each member in the style; a single value is `name=value` in any
      case (_, OneOf(_, members))                              =>
        members.filterNot(isSingle).flatMap(checkQueryShape(_, style, explode, path))
      case (_, ObjectItems(_, _))                              => noArrayOfObjects(shape, style, path)
      case (FORM, Fields(_, _)) if explode                     => Nil
      case (FORM, Fields(_, fs))                               =>
        checkFlatFields(path, fs, FORM).map(e => e.copy(hint = Some("use explode=true or style=deepObject, or " + e.hint.get)))
      case (FORM, _)                                           => checkFlat(shape, FORM, path)
      case (SPACEDELIMITED | PIPEDELIMITED, Items(_))          => Nil
      case (SPACEDELIMITED | PIPEDELIMITED, Fields(_, fs)) if !explode => checkFlatFields(path, fs, style)
      case (SPACEDELIMITED | PIPEDELIMITED, MapOf(_, v)) if !explode && isSingle(v) => Nil
      case (SPACEDELIMITED | PIPEDELIMITED, _)                 => styleError(path, shape, s"style=${style.specName} applies to arrays, and to objects with explode=false")
      // explode has no effect for deepObject (OpenAPI 3.2), and false is its default, so a
      // spec that only says style: deepObject passes explode=false
      case (DEEPOBJECT, Fields(_, _))                          => Nil
      case (DEEPOBJECT, MapOf(_, v)) if isSingle(v)            => Nil
      case (DEEPOBJECT, _)                                     => styleError(path, shape, "deepObject applies to objects only")
      case (MATRIX | LABEL | SIMPLE, _)                        => styleError(path, shape, s"style=${style.specName} is not a query style")

  // ---- the rule chain -------------------------------------------------------------
  /** Derives the encoder of one parameter type: walks it once, node by node, through a fixed
    * chain of rules (named as in Hearth and Kindlings: useImplicitWhenAvailable, handleAs…).
    */
  private final class EncoderDerivation(using val q: Quotes):
    import q.reflect.*

    private val foundErrors = collection.mutable.ListBuffer.empty[DerivationError]
    def errors: List[DerivationError] = foundErrors.toList

    def showType[T: Type]: String = TypeRepr.of[T].show(using Printer.TypeReprShortCode)
    private def showType(t: TypeRepr): String = t.show(using Printer.TypeReprShortCode)

    private lazy val namedAnnot = Symbol.requiredClass("com.github.plokhotnyuk.jsoniter_scala.macros.named")
    private def typeName(t: TypeRepr): TypeName = TypeName(showType(t))

    private val invalid = DerivedEncoder(Shape.Invalid, _ => '{ ParamValue.Absent }, Some(_ => '{ "" }))

    private def fail(path: List[String], t: TypeRepr, msg: String, hint: String = null): DerivedEncoder =
      foundErrors += DerivationError(path, showType(t), msg, Option(hint))
      invalid

    private def scalar(t: TypeRepr, f: Encode[String]): DerivedEncoder =
      DerivedEncoder(Shape.Scalar(typeName(t)), x => '{ ParamValue.Scalar(${ f(x) }) }, Some(f))

    /** Built-in scalars, keyed by class name: a lookup by the type's symbol needs no TypeRepr.of. */
    private val builtInScalars: Map[String, Encode[String]] = Map(
      "java.lang.String"         -> (x => x.asExprOf[String]),
      "scala.Boolean"            -> (x => '{ ${ x.asExprOf[Boolean] }.toString }),
      "scala.Byte"               -> (x => '{ ${ x.asExprOf[Byte] }.toString }),
      "scala.Short"              -> (x => '{ ${ x.asExprOf[Short] }.toString }),
      "scala.Int"                -> (x => '{ ${ x.asExprOf[Int] }.toString }),
      "scala.Long"               -> (x => '{ ${ x.asExprOf[Long] }.toString }),
      "scala.Float"              -> (x => '{ ParamSerializer.plainNumber(${ x.asExprOf[Float] }) }),
      "scala.Double"             -> (x => '{ ParamSerializer.plainNumber(${ x.asExprOf[Double] }) }),
      "scala.math.BigDecimal"    -> (x => '{ ParamSerializer.plainNumber(${ x.asExprOf[BigDecimal] }) }),
      "java.util.UUID"           -> (x => '{ ${ x.asExprOf[java.util.UUID] }.toString }),
      "java.net.URI"             -> (x => '{ ${ x.asExprOf[java.net.URI] }.toString }),
      // toString is ISO_LOCAL_DATE, written without the formatter
      "java.time.LocalDate"      -> (x => '{ ${ x.asExprOf[java.time.LocalDate] }.toString }),
      "java.time.OffsetDateTime" -> (x => '{ ParamSerializer.dateTime(${ x.asExprOf[java.time.OffsetDateTime] }) })
    )

    // Class symbols for the container rules: `derivesFrom` is a flag check, cheaper than `<:<`.
    private lazy val optionSym   = Symbol.requiredClass("scala.Option")
    private lazy val mapSym      = Symbol.requiredClass("scala.collection.Map")
    private lazy val iterableSym = Symbol.requiredClass("scala.collection.Iterable")

    private type Rule = (TypeRepr, List[String], Set[Symbol]) => Option[DerivedEncoder]

    /** Fixed order: the first rule that applies decides. Built-in scalars and Option come
      * before user instances: the implicit search for a ParamEncoder is the costliest step,
      * and these are the most common nodes. Everything else can be given a ParamEncoder.
      */
    private val rules: List[Rule] =
      List(
        useBuiltInSupport,
        handleAsOption,
        useImplicitWhenAvailable,
        handleAsUnion,
        handleAsMap,
        handleAsCollection,
        handleAsEnum,
        handleAsCaseClass,
        handleAsSealed
      )

    def deriveEncoder[T: Type](name: String): DerivedEncoder = deriveRecursively(TypeRepr.of[T], List(name), Set.empty)

    private def deriveRecursively(tpe: TypeRepr, path: List[String], visiting: Set[Symbol]): DerivedEncoder =
      val t = tpe.dealias.widen
      rules.iterator.map(_(t, path, visiting)).collectFirst { case Some(d) => d }
        .getOrElse(fail(path, t, "no rule knows how to send this type as a parameter", s"give a ParamEncoder[${showType(t)}] in scope"))

    /** A part that must be a single value (a map value): the encoder itself, or the problem
      * reported and the stand-in. Not an `Encode` result: a method that returns a context
      * function has all of its body deferred to the call, and the report with it.
      */
    private def requireSingle(d: DerivedEncoder, path: List[String], t: TypeRepr, what: String): DerivedEncoder =
      if d.encodeSingle.isDefined then d
      else
        fail(path, t, s"$what that are arrays or objects: $implementationDefined",
          s"send the parameter with content: application/json, or give a ParamEncoder[${showType(t)}] in scope")

    private def useImplicitWhenAvailable: Rule = (t, path, _) =>
      t.asType match
        case '[a] =>
          Expr.summon[ParamEncoder[a]].map { enc =>
            val where = Expr(path.mkString("."))
            DerivedEncoder(Shape.Custom(typeName(t)),
              x => '{ $enc.encode(${ x.asExprOf[a] }) },
              Some(x => '{ ParamSerializer.expectSingle($enc.encode(${ x.asExprOf[a] }), $where) }))
          }

    private lazy val byteArray = TypeRepr.of[Array[Byte]]

    /** The scalars above, and `format: byte` (`Array[Byte]`), sent as base64 (RFC 4648). */
    private def useBuiltInSupport: Rule = (t, _, _) =>
      t match
        case _: TypeRef            => builtInScalars.get(t.typeSymbol.fullName).map(scalar(t, _))
        case _ if t =:= byteArray =>
          Some(scalar(t, x => '{ java.util.Base64.getEncoder.encodeToString(${ x.asExprOf[Array[Byte]] }) }))
        case _                     => None

    private def typeArg(t: TypeRepr, of: Symbol, i: Int): TypeRepr = t.baseType(of).typeArgs(i)

    /** A union, such as `String | Int` or `String | Seq[String]`: sent as the member that the
      * value is, which only the value tells. Checked in the union's order at runtime.
      */
    private def handleAsUnion: Rule = (t, path, visiting) =>
      t match
        case _: OrType =>
          val members = unionMembers(t).map(member => member -> deriveRecursively(member, path, visiting))
          // Seq[Int] and Seq[String] are one class at runtime
          val classes = members.map((member, _) => member.typeSymbol)
          if classes.distinct.sizeIs < classes.size then
            Some(fail(path, t, "a union with members of the same class, which a value does not tell apart",
              s"give a ParamEncoder[${showType(t)}] in scope"))
          else if members.forall((_, d) => d.encodeSingle.isDefined) then
            Some(scalar(t, x =>
              members.foldRight[Expr[String]]('{ throw IllegalArgumentException(s"not a member of the union: ${$x}") }) {
                case ((member, d), otherwise) => ifMember(member, x)(d.encodeSingle.get(_), otherwise)
              }))
          else
            Some(DerivedEncoder(Shape.OneOf(typeName(t), members.map((_, d) => d.shape)),
              x => members.foldRight[Expr[ParamValue]]('{ throw IllegalArgumentException(s"not a member of the union: ${$x}") }) {
                case ((member, d), otherwise) => ifMember(member, x)(d.encode(_), otherwise)
              },
              None))
        case _ => None

    /** `encode(x)` if `x` is of the member's class: of an applied type (`Seq[String]`) only the
      * class is there to check at runtime, and no other member has it.
      */
    private def ifMember[R: Type](member: TypeRepr, x: Expr[Any])(encode: Quotes ?=> Expr[Any] => Expr[R], otherwise: Expr[R])(
        using Quotes): Expr[R] =
      member.asType match
        case '[memberType] =>
          '{ if ${ x }.isInstanceOf[memberType @unchecked] then ${ encode('{ ${ x }.asInstanceOf[memberType] }) } else $otherwise }

    private def unionMembers(t: TypeRepr): List[TypeRepr] = t.dealias match
      case OrType(a, b) => unionMembers(a) ++ unionMembers(b)
      case other        => List(other.widen)

    private def handleAsOption: Rule = (t, path, visiting) =>
      Option.when(t.derivesFrom(optionSym)) {
        val inner = typeArg(t, optionSym, 0)
        val d     = deriveRecursively(inner, path, visiting)
        inner.asType match
          case '[e] =>
            DerivedEncoder(d.shape,
              x => '{ ${ x.asExprOf[Option[e]] } match
                case Some(v) => ${ d.encode('v) }
                case None    => ParamValue.Absent
              },
              None)
      }

    /** An item's or map value's type without its Option, and whether it had one: a None in an
      * array or a map is left out, as RFC 6570 does with an undefined member (an empty string is
      * a value of its own).
      */
    private def withoutOption(t: TypeRepr): (TypeRepr, Boolean) =
      val item = t.dealias.widen
      if item.derivesFrom(optionSym) then (typeArg(item, optionSym, 0), true) else (t, false)

    private def handleAsMap: Rule = (t, path, visiting) =>
      Option.when(t.derivesFrom(mapSym) && typeArg(t, mapSym, 0) =:= TypeRepr.of[String]) {
        val (v, optional) = withoutOption(typeArg(t, mapSym, 1))
        val p             = path :+ "<value>"
        val d             = deriveRecursively(v, p, visiting)
        val single        = requireSingle(d, p, v, "map values")
        v.asType match
          case '[e] =>
            def entries(x: Expr[Any])(using Quotes): Expr[Seq[(String, e)]] =
              if optional then '{ ${ x.asExprOf[scala.collection.Map[String, Option[e]]] }.toSeq.collect { case (k, Some(v)) => k -> v } }
              else '{ ${ x.asExprOf[scala.collection.Map[String, e]] }.toSeq }
            // not single: already reported by requireSingle; Invalid keeps the style checks quiet
            DerivedEncoder(Shape.MapOf(typeName(t), if d.encodeSingle.isDefined then d.shape else Shape.Invalid),
              x => '{ ParamValue.Fields(${ entries(x) }.map((k, v) => k -> ParamValue.Scalar(${ single.encodeSingle.get('v) }))) },
              None)
      }

    private def handleAsCollection: Rule = (t, path, visiting) =>
      Option.when(t.derivesFrom(iterableSym)) {
        val (elem, optional) = withoutOption(typeArg(t, iterableSym, 0))
        val p                = path :+ "<item>"
        val d                = deriveRecursively(elem, p, visiting)
        elem.asType match
          case '[e] =>
            def items(x: Expr[Any])(using Quotes): Expr[Iterator[e]] =
              if optional then '{ ${ x.asExprOf[Iterable[Option[e]]] }.iterator.flatten }
              else '{ ${ x.asExprOf[Iterable[e]] }.iterator }
            (d.encodeSingle, d.shape) match
              case (Some(str), _) =>
                DerivedEncoder(Shape.Items(typeName(t)),
                  x => '{ ParamValue.Items(${ items(x) }.map(v => ${ str('v) }).toSeq) },
                  None)
              case (None, Shape.Fields(_, _)) =>
                // objects: indexed, so deepObject reads `name[0][field]`
                DerivedEncoder(Shape.ObjectItems(typeName(t), d.shape),
                  x => '{ ParamValue.Fields(${ items(x) }.zipWithIndex.map((v, i) => i.toString -> ${ d.encode('v) }).toSeq) },
                  None)
              case (None, _) =>
                fail(p, elem, s"array items that are arrays or maps: $implementationDefined",
                  s"send the parameter with content: application/json, or give a ParamEncoder[${showType(elem)}] in scope")
      }

    private def handleAsEnum: Rule = (t, path, _) =>
      Option.when(t.typeSymbol.flags.is(Flags.Enum)) {
        t.asType match
          case '[e] =>
            Expr.summon[com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec[e]] match
              case Some(codec) => scalar(t, x => '{ ParamSerializer.enumWireValue(${ x.asExprOf[e] })(using $codec) })
              case None        => fail(path, t, "enum has no JsonValueCodec to read its wire value from")
      }

    /** The wire name: jsoniter's @named if present, else the Scala field name. */
    private def wireName(cls: Symbol, field: Symbol): String =
      val ctorParam = cls.primaryConstructor.paramSymss.flatten.find(_.name == field.name)
      (field.annotations ++ ctorParam.toList.flatMap(_.annotations)).collectFirst {
        case Apply(Select(New(tpt), _), List(Literal(StringConstant(n)))) if tpt.tpe.typeSymbol.equals(namedAnnot) => n
      }.getOrElse(field.name)

    private def handleAsCaseClass: Rule = (t, path, visiting) =>
      val cls = t.typeSymbol
      Option.when(cls.isClassDef && cls.flags.is(Flags.Case)) {
        if visiting(cls) then fail(path, t, "recursive type", s"give a ParamEncoder[${showType(t)}] in scope")
        else
          val fs = cls.caseFields.map { f =>
            val wire = wireName(cls, f)
            (f, wire, deriveRecursively(t.memberType(f), path :+ wire, visiting + cls))
          }
          t.asType match
            case '[c] =>
              DerivedEncoder(
                Shape.Fields(typeName(t), fs.map((_, wire, d) => wire -> d.shape)),
                x => '{
                  val obj: c = ${ x.asExprOf[c] }
                  ParamValue.Fields(${
                    Expr.ofSeq(fs.map((f, wire, d) => '{ ${ Expr(wire) } -> ${ d.encode(selectField('obj, f.name)) } }))
                  })
                },
                None)
      }

    /** oneOf/anyOf models: sent as their JSON, which is what a parameter with `content` carries. */
    private def handleAsSealed: Rule = (t, path, _) =>
      Option.when(t.typeSymbol.flags.is(Flags.Sealed)) {
        t.asType match
          case '[e] =>
            Expr.summon[com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec[e]] match
              case Some(codec) => scalar(t, x => '{ ParamSerializer.json(${ x.asExprOf[e] })(using $codec) })
              case None => fail(path, t, "oneOf/anyOf model has no JsonValueCodec to send it as JSON",
                s"give a ParamEncoder[${showType(t)}] in scope")
      }
