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

import com.github.plokhotnyuk.jsoniter_scala.core.{JsonValueCodec, WriterConfig, readFromString, writeToString}
import com.github.plokhotnyuk.jsoniter_scala.macros.JsonCodecMaker
import sttp.model.Uri.QuerySegment

/** A parameter value after encoding, before a style lays it out on the wire. */
enum ParamValue derives CanEqual:
  case Absent
  case Scalar(value: String)
  case Items(values: Seq[String])
  case Fields(fields: Seq[(String, ParamValue)])

/** Provide a given of this to control how a type is sent as a parameter. It is found
  * at every level: for the parameter itself, a field, or a collection element. Two kinds of
  * type are not looked up: the built-in scalars (String, Boolean, Byte, Short, Int, Long,
  * Float, Double, BigDecimal, UUID, URI, LocalDate, OffsetDateTime, and Array[Byte] for
  * `format: byte`, sent as base64), whose wire format the spec's type and format fix, and
  * Option, which only says whether a value is sent.
  */
trait ParamEncoder[T]:
  def encode(value: T): ParamValue

object ParamEncoder:
  def scalar[T](f: T => String): ParamEncoder[T] = v => ParamValue.Scalar(f(v))

/** The small runtime core: serializes an encoded value for one location, by its style and explode.
  * Types that do not fit the style are rejected at compile time. What only the value tells
  * throws an IllegalArgumentException, when the request is built: a NaN or infinite number, a
  * control character in a header, or a user ParamEncoder's output that does not fit the style.
  */
object ParamSerializer:
  import ParamValue.*

  /** A style the location does not allow. The generated code never passes one, and the macro
    * rejects it at compile time: this is for a call written by hand.
    */
  private def styleNotAllowed(style: ParamStyle, allowed: Seq[ParamStyle], location: String): Nothing =
    throw IllegalArgumentException(
      s"style=${style.specName} is not allowed in $location; OpenAPI allows ${allowed.map(_.specName).mkString(", ")}")

  private def requireStyle(style: ParamStyle, allowed: Seq[ParamStyle], location: String): Unit =
    if !allowed.contains(style) then styleNotAllowed(style, allowed, location)

  private val stringCodec: JsonValueCodec[String] = JsonCodecMaker.make

  /** An enum's value as it appears in JSON, without the quotes of a JSON string. */
  def enumWireValue[T: JsonValueCodec](v: T): String = v match
    // a case without parameters is a singleton whose wire value never changes: written once,
    // then read from the cache, as writing and reading back the JSON costs more than the rest
    // of the parameter. The codec is kept with it, so another codec of the type is not misled.
    case singleton: scala.runtime.EnumValue =>
      val codec  = summon[JsonValueCodec[T]]
      val cached = enumWireValues.get(singleton)
      if cached != null && (cached._1 eq codec) then cached._2
      else
        val wire = unquoted(writeToString(v))
        enumWireValues.put(singleton, (codec, wire))
        wire
    case _ => unquoted(writeToString(v))

  private val enumWireValues = java.util.concurrent.ConcurrentHashMap[AnyRef, (JsonValueCodec[?], String)]()

  /** A text as a JSON string. */
  def quoted(text: String): String = writeToString(text)(using stringCodec)

  /** The text of a JSON string, and any other JSON as it is. */
  def unquoted(json: String): String =
    if json.startsWith("\"") then readFromString(json)(using stringCodec) else json

  def json[T: JsonValueCodec](v: T): String = writeToString(v)

  private val asciiOnly = WriterConfig.withEscapeUnicode(true)

  /** JSON with every non-ASCII character escaped as `\uXXXX`, for a header value. */
  def asciiJson[T: JsonValueCodec](v: T): String = writeToString(v, asciiOnly)

  /** A number in plain notation (`10000000000`, `0.0000001`), never in scientific notation
    * (`1.0E10`, `1E-7`), which servers that read a plain decimal reject. Values without an
    * exponent keep the form they have (`1.5`, `2.0`). NaN and the infinities are not numbers
    * in JSON or in decimal notation, so they cannot be sent.
    */
  def plainNumber(d: Double): String =
    if d.isNaN || d.isInfinite then throw IllegalArgumentException(s"$d cannot be sent as a number")
    plain(d.toString)

  def plainNumber(f: Float): String =
    if f.isNaN || f.isInfinite then throw IllegalArgumentException(s"$f cannot be sent as a number")
    plain(f.toString)

  def plainNumber(b: BigDecimal): String = b.bigDecimal.toPlainString

  /** A `date-time` (RFC 3339) as ISO_OFFSET_DATE_TIME writes it: seconds always, a fraction
    * without trailing zeros, `Z` or the offset. Written directly, in under half the formatter's
    * time; a year outside 0000-9999, which needs a sign or more digits, is left to the formatter.
    */
  def dateTime(t: java.time.OffsetDateTime): String =
    val year = t.getYear
    if year < 0 || year > 9999 then java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(t)
    else
      val b = new java.lang.StringBuilder(35)
      digits(b, year, 4).append('-')
      digits(b, t.getMonthValue, 2).append('-')
      digits(b, t.getDayOfMonth, 2).append('T')
      digits(b, t.getHour, 2).append(':')
      digits(b, t.getMinute, 2).append(':')
      digits(b, t.getSecond, 2): Unit
      var fraction = t.getNano
      if fraction != 0 then
        var width = 9
        while fraction % 10 == 0 do
          fraction /= 10
          width -= 1
        digits(b.append('.'), fraction, width): Unit
      b.append(t.getOffset.getId).toString

  /** `value`, zero-padded to `width` digits. */
  private def digits(b: java.lang.StringBuilder, value: Int, width: Int): java.lang.StringBuilder =
    var divisor = 1
    var i       = 1
    while i < width do
      divisor *= 10
      i += 1
    while divisor > 0 do
      b.append(('0' + value / divisor % 10).toChar)
      divisor /= 10
    b

  private def plain(s: String): String =
    if s.indexOf('E') < 0 then s else java.math.BigDecimal(s).stripTrailingZeros.toPlainString

  def expectSingle(v: ParamValue, where: String): String = v match
    case Scalar(s) => s
    case other     => throw IllegalArgumentException(s"$where: expected a single value, got $other")

  /** Single-valued fields, absent ones dropped, names and values passed through `encode`. */
  private def flatFields(where: String, fs: Seq[(String, ParamValue)], encode: String => String = identity): Seq[(String, String)] =
    fs.collect {
      case (k, Scalar(s)) => encode(k) -> encode(s)
      case (k, other) if other != Absent =>
        throw IllegalArgumentException(s"$where.$k: expected a single value, got $other")
    }

  /** Exploded: `k=v` pairs joined by pairSep; otherwise `k,v,k,v`, as RFC 6570 lists them. */
  private def joinPairs(
      kvs: Seq[(String, String)], explode: Boolean, keyValueSep: String, pairSep: String): String =
    val b  = new java.lang.StringBuilder
    val it = kvs.iterator
    while it.hasNext do
      val (k, s) = it.next()
      b.append(k).append(if explode then keyValueSep else ",").append(s)
      if it.hasNext then b.append(if explode then pairSep else ","): Unit
    b.toString

  /** The items joined by `separator`, each passed through `encode`. */
  private def joinItems(xs: Seq[String], separator: String, encode: String => String): String =
    val b  = new java.lang.StringBuilder
    val it = xs.iterator
    while it.hasNext do
      b.append(encode(it.next()))
      if it.hasNext then b.append(separator): Unit
    b.toString

  /** One query or form entry: a single value, or items joined by a delimiter. Kept apart so
    * a query can escape a delimiter inside an item but not the one between items.
    */
  private enum EntryValue:
    case Single(value: String)
    case Delimited(items: Seq[String], delimiter: String)

  private def entries(
      name: String, v: ParamValue, style: ParamStyle, explode: Boolean): Seq[(String, EntryValue)] =
    v match
      case Absent                  => Seq.empty
      case Scalar(s)               => Seq(name -> EntryValue.Single(s))
      case Items(xs) if xs.isEmpty => Seq.empty
      case Items(xs) if explode    => xs.map(name -> EntryValue.Single(_))
      case Items(xs)               => Seq(name -> EntryValue.Delimited(xs, delimiter(style)))
      case Fields(fs) if style == ParamStyle.DEEPOBJECT =>
        deepObjectEntries(name, fs).map((k, s) => k -> EntryValue.Single(s))
      case Fields(fs) if explode   => explodedEntries(fs)
      case Fields(fs) =>
        val kvs = flatFields(name, fs)
        if kvs.isEmpty then Seq.empty
        else Seq(name -> EntryValue.Delimited(kvs.flatMap((k, s) => Seq(k, s)), delimiter(style)))

  /** style=form, explode=true: every property under its own name. An array repeats the name;
    * a nested object, which the spec leaves undefined, uses deepObject's brackets.
    */
  private def explodedEntries(fs: Seq[(String, ParamValue)]): Seq[(String, EntryValue)] =
    fs.flatMap {
      case (k, Absent)     => Seq.empty
      case (k, Scalar(s))  => Seq(k -> EntryValue.Single(s))
      case (k, Items(xs))  => xs.map(k -> EntryValue.Single(_))
      case (k, Fields(nf)) => deepObjectEntries(k, nf).map((kk, s) => kk -> EntryValue.Single(s))
    }

  /** style=deepObject: `name[a][b]=v`; array items are indexed, `name[a][0]=v`. */
  private def deepObjectEntries(prefix: String, fs: Seq[(String, ParamValue)]): Seq[(String, String)] =
    fs.flatMap {
      case (k, Absent)     => Seq.empty
      case (k, Scalar(s))  => Seq(s"$prefix[$k]" -> s)
      case (k, Fields(nf)) => deepObjectEntries(s"$prefix[$k]", nf)
      case (k, Items(xs))  => xs.zipWithIndex.map((x, i) => s"$prefix[$k][$i]" -> x)
    }

  private def delimiter(style: ParamStyle): String = style match
    case ParamStyle.SPACEDELIMITED => " "
    case ParamStyle.PIPEDELIMITED  => "|"
    case _                         => ","

  /** RFC 6570 expansion, which OAS uses for every style, with allowReserved=false (the
    * default): every character but RFC 3986's unreserved ones is percent-encoded, a space as
    * `%20`. So a literal `,` `.` `;` `=` `|` can only be a style's own delimiter, never part of
    * a value.
    */
  private def pctEncode(s: String): String = pctEncodeExcept(s, unreserved, keepEscapes = false)

  /** The ASCII characters a mode leaves as they are: letters, digits and those of `others`. */
  private def asciiSet(others: String): Array[Boolean] =
    val kept = new Array[Boolean](128)
    for c <- ('a' to 'z') ++ ('A' to 'Z') ++ ('0' to '9') ++ others do kept(c) = true
    kept

  private val unreserved   = asciiSet("-._~")
  private val reservedKept = asciiSet("-._~:/?#[]@!$&'()*+,;=")

  private def isHexDigit(b: Byte): Boolean =
    (b >= '0' && b <= '9') || (b >= 'a' && b <= 'f') || (b >= 'A' && b <= 'F')

  /** Percent-encodes the UTF-8 bytes of `s`, but for the ASCII characters of `kept` and, with
    * keepEscapes, `%XX` escapes that are there already. A value that needs no escape is returned
    * as it is. Otherwise one pass writes into an array large enough for every byte escaped: a
    * second pass to size it exactly costs more than the bytes it saves.
    */
  private def pctEncodeExcept(s: String, kept: Array[Boolean], keepEscapes: Boolean): String =
    var i = 0
    while i < s.length && { val c = s.charAt(i); c < 128 && kept(c) } do i += 1
    if i == s.length then s
    else
      // the characters before `i` are ASCII: one byte each, at the same index
      val bytes = s.getBytes(java.nio.charset.StandardCharsets.UTF_8)
      val out   = new Array[Byte](i + (bytes.length - i) * 3)
      System.arraycopy(bytes, 0, out, 0, i)
      var o = i
      var j = i
      while j < bytes.length do
        val b = bytes(j)
        if (b >= 0 && kept(b)) ||
            (keepEscapes && b == '%' && j + 2 < bytes.length && isHexDigit(bytes(j + 1)) && isHexDigit(bytes(j + 2)))
        then
          out(o) = b
          o += 1
        else
          val c = b & 0xff
          out(o) = '%'
          out(o + 1) = hexDigits(c >> 4)
          out(o + 2) = hexDigits(c & 0xf)
          o += 3
        j += 1
      // every byte written is ASCII, so ISO-8859-1 decodes it as a plain copy
      new String(out, 0, o, java.nio.charset.StandardCharsets.ISO_8859_1)

  private val hexDigits: Array[Byte] = "0123456789ABCDEF".getBytes(java.nio.charset.StandardCharsets.US_ASCII)

  /** allowReserved=true: RFC 6570 reserved expansion. RFC 3986's reserved characters and existing
    * `%XX` escapes pass through unchanged; everything else is encoded as by pctEncode. Only the
    * caller knows which reserved characters are data: OpenAPI leaves it to them to escape those
    * that a query does not allow (`#` `[` `]`) or gives a meaning (`&` `=` `+`), e.g. as `%23`.
    */
  private def pctEncodeAllowingReserved(s: String): String = pctEncodeExcept(s, reservedKept, keepEscapes = true)

  // the encoders as function values, made once rather than on every call that passes one
  private val unreservedEncoder: String => String = pctEncode
  private val reservedEncoder: String => String   = pctEncodeAllowingReserved
  private val pathEncoder: String => String       = pctEncodePath

  /** Query parameters. */
  def query(
      name: String, v: ParamValue, style: ParamStyle, explode: Boolean, allowReserved: Boolean = false
  ): Seq[QuerySegment] =
    requireStyle(style, ParamStyle.inQuery, "a query")
    v match
      // the common cases, kept in this small method so the JIT inlines it into the caller
      case Absent                           => Nil
      case Scalar(s)                        => keyValue(pctEncode(name), encodeValue(s, allowReserved)) :: Nil
      case Items(xs) if explode && xs.nonEmpty =>
        val encodedName = pctEncode(name)
        xs.map(x => keyValue(encodedName, encodeValue(x, allowReserved)))
      case _                                => structuredQuery(name, v, style, explode, allowReserved)

  /** Delimited arrays and objects, written straight to segments: names and brackets are encoded
    * part by part, which gives the same text as encoding the whole key, as percent-encoding works
    * byte by byte.
    */
  private def structuredQuery(
      name: String, v: ParamValue, style: ParamStyle, explode: Boolean, allowReserved: Boolean): Seq[QuerySegment] =
    val encode = if allowReserved then reservedEncoder else unreservedEncoder
    v match
      case Items(xs) if xs.isEmpty => Nil
      case Items(xs)               => keyValue(pctEncode(name), joinItems(xs, encodedDelimiter(style), encode)) :: Nil
      case Fields(fs) if style == ParamStyle.DEEPOBJECT =>
        val out = List.newBuilder[QuerySegment]
        deepObjectSegments(out, pctEncode(name), fs, encode)
        out.result()
      case Fields(fs) if explode =>
        // style=form: every property under its own name; an array repeats the name, and a nested
        // object, which the spec leaves undefined, uses deepObject's brackets
        val out = List.newBuilder[QuerySegment]
        fs.foreach {
          case (_, Absent)     => ()
          case (k, Scalar(s))  => out += keyValue(pctEncode(k), encode(s))
          case (k, Items(xs))  =>
            val encodedKey = pctEncode(k)
            xs.foreach(x => out += keyValue(encodedKey, encode(x)))
          case (k, Fields(nf)) => deepObjectSegments(out, pctEncode(k), nf, encode)
        }
        out.result()
      case Fields(fs) =>
        val kvs = flatFields(name, fs, encode)
        if kvs.isEmpty then Nil
        else keyValue(pctEncode(name), joinItems(kvs.flatMap((k, s) => k :: s :: Nil), encodedDelimiter(style), identity)) :: Nil
      case _ => Nil // Absent and Scalar are handled by query

  private def encodeValue(s: String, allowReserved: Boolean): String =
    if allowReserved then pctEncodeAllowingReserved(s) else pctEncode(s)

  /** The delimiter between items, as RFC 6570 writes it: `,` as it is, the others percent-encoded. */
  private def encodedDelimiter(style: ParamStyle): String = style match
    case ParamStyle.SPACEDELIMITED => "%20"
    case ParamStyle.PIPEDELIMITED  => "%7C"
    case _                         => ","

  /** style=deepObject: `name[a][b]=v`; array items are indexed, `name[a][0]=v`. */
  private def deepObjectSegments(
      out: collection.mutable.Builder[QuerySegment, ?], encodedPrefix: String, fs: Seq[(String, ParamValue)],
      encode: String => String): Unit =
    fs.foreach {
      case (_, Absent)     => ()
      case (k, Scalar(s))  => out += keyValue(bracketed(encodedPrefix, pctEncode(k)), encode(s))
      case (k, Fields(nf)) => deepObjectSegments(out, bracketed(encodedPrefix, pctEncode(k)), nf, encode)
      case (k, Items(xs))  =>
        val key = bracketed(encodedPrefix, pctEncode(k))
        val it  = xs.iterator
        var i   = 0
        while it.hasNext do
          out += keyValue(bracketed(key, Integer.toString(i)), encode(it.next()))
          i += 1
    }

  /** `prefix[key]`, its brackets percent-encoded. */
  private def bracketed(encodedPrefix: String, encodedKey: String): String =
    new java.lang.StringBuilder(encodedPrefix.length + encodedKey.length + 6)
      .append(encodedPrefix).append("%5B").append(encodedKey).append("%5D").toString

  /** A query entry whose name and value are percent-encoded already. The name is encoded like
    * a value, so a space in it is `%20` too, not sttp's `+`.
    */
  private def keyValue(encodedName: String, encodedValue: String): QuerySegment =
    QuerySegment.KeyValue(encodedName, encodedValue, keyEncoding = identity, valueEncoding = identity)

  /** A query parameter with `content: application/json`: the value as JSON, or nothing. */
  def queryJson(name: String, json: Option[String]): Seq[QuerySegment] =
    json match
      case Some(j) => keyValue(pctEncode(name), pctEncode(j)) :: Nil
      case None    => Nil

  /** A header parameter with `content: application/json`: the JSON as is (written ASCII-only). */
  def headerJson(name: String, json: Option[String]): Map[String, String] =
    json.map(name -> _).toMap

  /** A path parameter with `content: application/json`: the JSON as one percent-encoded segment. */
  def pathJson(json: Option[String]): String =
    json.fold("")(pctEncode)

  /** A cookie parameter with `content: application/json`. The spec does not say how to encode
    * it; RFC 6265 does not allow `"` `,` `;` or spaces in a cookie value, so it is percent-encoded.
    */
  def cookieJson(name: String, json: Option[String]): Seq[(String, String)] =
    json.toSeq.map(j => name -> pctEncode(j))

  /** An application/x-www-form-urlencoded body, from the segments of each field: they are
    * encoded already, as in a query.
    */
  def urlencodedBody(fields: Seq[QuerySegment]*): String =
    val b = new java.lang.StringBuilder
    fields.foreach(_.foreach {
      case QuerySegment.KeyValue(name, value, _, _) =>
        if b.length > 0 then b.append('&'): Unit
        b.append(name).append('=').append(value)
      case _ => ()
    })
    b.toString

  /** Fields of a multipart body. */
  def multipart(name: String, v: ParamValue, style: ParamStyle, explode: Boolean): Seq[(String, String)] =
    requireStyle(style, ParamStyle.inFormField, "a form field")
    v match
      // the common cases, without the entries in between
      case Absent               => Nil
      case Scalar(s)            => (name -> s) :: Nil
      case Items(xs) if explode => xs.map(name -> _)
      case _ =>
        entries(name, v, style, explode).map {
          case (k, EntryValue.Single(s))           => k -> s
          case (k, EntryValue.Delimited(items, d)) => k -> items.mkString(d)
        }

  /** Header parameters: style=simple. Values are sent as they are, not percent-encoded, so a
    * control character (CR and LF above all, which would end the header) is rejected rather
    * than sent. Non-ASCII text is passed on: HTTP only allows it as opaque bytes (RFC 9110
    * §5.5), so use `content: application/json` for text that may contain it.
    */
  def header(name: String, v: ParamValue, explode: Boolean): Map[String, String] =
    val values = v match
      case Absent                  => Map.empty
      case Scalar(s)               => Map(name -> s)
      case Items(xs) if xs.isEmpty => Map.empty
      case Items(xs)               => Map(name -> xs.mkString(","))
      case Fields(fs) =>
        val kvs = flatFields(name, fs)
        if kvs.isEmpty then Map.empty else Map(name -> joinPairs(kvs, explode, "=", ","))
    values.foreach { (n, s) =>
      if s.exists(c => (c < ' ' && c != '\t') || c == '\u007f') then
        throw IllegalArgumentException(s"header $n: a header value cannot contain control characters such as CR or LF")
    }
    values

  /** A path value. `.` and `..` are unreserved, so RFC 6570 leaves them as they are, but as a
    * whole segment clients, proxies and servers remove them as dot segments (RFC 3986 §5.2.4)
    * and the request goes to another path. As a value they are sent as `%2E` and `%2E%2E`, the
    * same text by RFC 3986 §2.3. The `.` that label style puts before a value is left alone,
    * as the spec's own examples show it.
    */
  private def pctEncodePath(s: String): String =
    if s == "." || s == ".." then s.replace(".", "%2E") else pctEncode(s)

  /** Path parameters: style=simple, label or matrix, as an already percent-encoded segment. An
    * empty array or object is undefined in RFC 6570 (§2.3), so it expands to nothing: no `.`
    * or `;name=` prefix.
    */
  def path(rawName: String, v: ParamValue, style: ParamStyle, explode: Boolean): String =
    requireStyle(style, ParamStyle.inPath, "a path")
    // each part is encoded as it is written, with no encoded copy of the value in between
    v match
      case Absent                  => ""
      case Items(xs) if xs.isEmpty => ""
      case Scalar(raw) =>
        val s = pctEncodePath(raw)
        style match
          case ParamStyle.SIMPLE => s
          case ParamStyle.LABEL  => "." + s
          case _                 => if s.isEmpty then ";" + pctEncode(rawName) else ";" + pctEncode(rawName) + "=" + s
      case Items(xs) =>
        style match
          case ParamStyle.SIMPLE => joinItems(xs, ",", pathEncoder)
          case ParamStyle.LABEL  => "." + joinItems(xs, if explode then "." else ",", pathEncoder)
          case _ =>
            val name = pctEncode(rawName)
            if explode then ";" + name + "=" + joinItems(xs, ";" + name + "=", pathEncoder)
            else ";" + name + "=" + joinItems(xs, ",", pathEncoder)
      case Fields(fs) =>
        val kvs = flatFields(rawName, fs, pathEncoder)
        if kvs.isEmpty then ""
        else style match
          case ParamStyle.SIMPLE => joinPairs(kvs, explode, "=", ",")
          case ParamStyle.LABEL  => "." + joinPairs(kvs, explode, "=", ".")
          case _ =>
            if explode then ";" + joinPairs(kvs, explode = true, "=", ";")
            else ";" + pctEncode(rawName) + "=" + joinPairs(kvs, explode = false, "", "")

  /** Cookie parameters. Their default style, and the only one the parser reads, is `form`: values
    * are percent-encoded as RFC 6570 does (OAS 3.2.0: `greeting=Hello%2C%20world%21`). With
    * explode=true each array item or object property is its own cookie (`color=blue; color=black`),
    * otherwise they are joined with commas into one.
    */
  def cookie(name: String, v: ParamValue, explode: Boolean): Seq[(String, String)] =
    v match
      case Absent                  => Nil
      case Scalar(s)               => (name -> pctEncode(s)) :: Nil
      case Items(xs) if xs.isEmpty => Nil
      case Items(xs) if explode    => xs.map(x => name -> pctEncode(x))
      case Items(xs)               => (name -> joinItems(xs, ",", unreservedEncoder)) :: Nil
      case Fields(fs) =>
        val kvs = flatFields(name, fs, unreservedEncoder)
        if kvs.isEmpty then Nil
        else if explode then kvs
        else (name -> joinPairs(kvs, explode = false, "", "")) :: Nil