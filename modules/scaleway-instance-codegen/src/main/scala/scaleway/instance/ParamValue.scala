/**
 * Instance API
 * Scaleway Instances are virtual machines in the cloud. Different [Instance types](https://www.scaleway.com/en/docs/instances/reference-content/choosing-instance-type/) offer different technical specifications in terms of vCPU, RAM, bandwidth and storage. Once you have created your Instance and installed your image of choice (e.g. an operating system), you can [connect to your Instance via SSH](https://www.scaleway.com/en/docs/instances/how-to/connect-to-instance/) to use it as you wish. When you are done using the Instance, you can delete it from your account.   <Message type=\"tip\"> To retrieve information about the different [images](#path-images) available to install on Scaleway Instances, check out our [Marketplace API](https://www.scaleway.com/en/developers/api/marketplace/). </Message>    ## Concepts  Refer to our [dedicated concepts page](https://www.scaleway.com/en/docs/instances/concepts/) to find definitions of all concepts and terminology related to Instances.     ## Quickstart  1. Configure your environment variables      <Message type=\"note\">     This is an optional step that seeks to simplify your usage of the Instances API. See [Availability Zones](#availability-zones) below for help choosing an Availability Zone. You can find your Project ID in the [Scaleway console](https://console.scaleway.com/project/settings).     </Message>      ```bash     export SCW_SECRET_KEY=\"<API secret key>\"     export SCW_DEFAULT_ZONE=\"<Scaleway Availability Zone>\"     export SCW_PROJECT_ID=\"<Scaleway Project ID>\"     ```  2. **Create an Instance**: Run the following command to create an Instance. You can customize the details in the payload (name, description, type, tags etc) to your needs: use the information below to adjust the payload as necessary.      ```bash     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       -H \"Content-Type: application/json\" \\       \"https://api.scaleway.com/instance/v1/zones/$SCW_DEFAULT_ZONE/servers\" \\         -d '{           \"name\": \"my-new-instance\",           \"project\": \"'\"$SCW_PROJECT_ID\"'\",           \"commercial_type\": \"GP1-S\",           \"image\": \"ubuntu_noble\",           \"enable_ipv6\": true,           \"volumes\": {             \"0\":{               \"size\": 300000000000,               \"volume_type\": \"l_ssd\"             }           }         }'     ```     | Parameter         | Description                                                                                                                                                                                                                       | Valid values                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |    |:------------------|:----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|    | `name`            | A name of your choice for the Instance (string)                                                                                                                                                                                   | Any string containing only alphanumeric characters, dots, spaces and dashes, e.g. `\"my-new-instance\"`.                                                                                                                                                                                                                                                                                                                                                                                                   |    | `project`         | The Project in which the Instance should be created (string)                                                                                                                                                                      | Any valid Scaleway Project ID (see above), e.g. `\"b4bd99e0-b389-11ed-afa1-0242ac120002\"`                                                                                                                                                                                                                                                                                                                                                                                                                 |    | `commercial-type` | The commercial Instance type to create (string)                                                                                                                                                                                   | Any valid ID of a Scaleway commercial Instance type, e.g. `\"GP1-S\"`, `\"PRO2-M\"`. Use the [List Instance Types](#path-instance-types-list-instance-types) endpoint to get a list of all valid Instance types and their IDs.                                                                                                                                                                                                                                                                               |    | `image`           | The image to install on the Instance, e.g. a particular OS (string)                                                                                                                                                               | Any Scaleway image label, e.g. `\"ubuntu_noble\"`, or any valid Scaleway image ID, e.g. `\"6fc0ade6-d6a3-4fb9-87ab-2444ac71e5c0\"` which is the ID for the `Ubuntu 24.04 Noble Numbat` image. Use the [List Instance Images](#path-images-list-instance-images) endpoint to get a list of all available images with their IDs and labels, or check out the [Scaleway Marketplace API](https://www.scaleway.com/en/developers/api/marketplace/).                                                              |    | `enable_ipv6`     | Whether to enable IPv6 on the Instance (boolean)                                                                                                                                                                                  | `true` or `false`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |    | `volumes`         | An object that specifies the storage volumes to attach to the Instance. For more information, see **Creating an Instance: the volumes object** in the [Technical information](#technical-information) section of this quickstart. | A (dictionary) object with a minimum of one key (`\"0\"`) whose value is another object containing the parameters `\"name\"` (a name for the volume), `\"size\"` (the size for the volume, in bytes), and `\"volume_type\"` (`\"l_ssd\"`). Additional keys for additional volumes should increment by 1 each time (the second volume would have a key of `1`.) Further parameters are available, and it is possible to attach existing volumes rather than creating a new one, or create a volume from a snapshot. |  3. **List your Instances**: run the following command to get a list of all the Instances in your account, with their details:      ```bash     curl -X GET \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"https://api.scaleway.com/instance/v1/zones/$SCW_DEFAULT_ZONE/servers/\"     ```  4. **Delete an Instance**: run the following command to delete an Instance, specified by its Instance ID:      ```bash     curl -X DELETE \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       -H \"Content-Type: application/json\" \\       \"https://api.scaleway.com/instance/v1/zones/$SCW_DEFAULT_ZONE/servers/<Instance-ID>\"     ```      The expected successful response is empty.   <Message type=\"requirement\"> - You have a [Scaleway account](https://console.scaleway.com/) - You have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page - You have [installed `curl`](https://curl.se/download.html) </Message>   ## Technical information  ### Availability Zones  Instances can be deployed in the following Availability Zones:  | Name      | API ID                | |-----------|-----------------------| | Paris     | `fr-par-1` `fr-par-2` `fr-par-3` | | Amsterdam | `nl-ams-1` `nl-ams-2` `nl-ams-3` | | Warsaw    | `pl-waw-1` `pl-waw-2` `pl-waw-3` |     ### Pagination  Most listing requests receive a paginated response. Requests against paginated endpoints accept two `query` arguments:  - `page`, a positive integer to choose which page to return. - `per_page`, an positive integer lower or equal to 100 to select the number of items to return per page. The default value is `50`.  Paginated endpoints usually also accept filters to search and sort results.These filters are documented along each endpoint documentation.  The `X-Total-Count` header contains the total number of items returned.     ### Creating an Instance: the volumes object  When [creating an Instance](#path-instances-create-an-instance) using the Scaleway API, the `volumes` object is **not strictly required**. However, the defaults vary depending on certain conditions:  1. If an image label is used:    - The default will be an `sbs_volume` volume.    - The size of this volume will be the OS size (typically 10GB in most cases).  2. If an image ID from the marketplace is used:    - If the Instance supports local storage:      - The default will be an `l_ssd` volume.      - The size of this volume will be the instance's maximum local storage capacity.    - Else, the volume created will depend on the marketplace's local_image type:      - SBS volume for instance_sbs type.      - l_ssd volume for instance_local type.  If you want to customize the storage configuration or add additional volumes, you will need to include the volumes object in your API request. This object should contain at least one (dictionary) object with a minimum of one key (`\"0\"`) whose value is another object containing the parameters `\"name\"` (a name for the volume), `\"size\"` (the size for the volume, in bytes), and `\"volume_type\"` (`\"sbs_volume\"` or `\"l_ssd\"`). Additional keys for additional volumes should increment by 1 each time (the second volume would have a key of `\"1\"`.)  Note that volume `size` must respect the volume constraints of the Instance's `commercial_type`: for each type of Instance, a minimum amount of storage is required, and there is also a maximum that cannot be exceeded. All Instance types support Block Storage (`sbs_volume`), some also support local storage (`l_ssd`). Read more about these constraints in the [List Instance types](#path-instance-types-list-instance-types) documentation, specifically the `volume_constraints` parameter for each type listed in the response  You can use the `volumes` object in different ways. The table below shows which parameters are required for each of the following use cases:  | Use case                | Required params       | Optional params     | Notes                                  | |-------------------------|-----------------------|---------------------|----------------------------------------| | Create a volume (`l_ssd`, `sbs_volume`) from a snapshot of an image  |  | `volume_type`, `size`, `boot` | If the `size` parameter is not set, the size of the volume will equal the size of the corresponding snapshot of the image. The image snapshot type should be compatible with the `volume_type`. | | Create a volume (`l_ssd`) from a snapshot     | `base_snapshot`, `name`, `volume_type` | `boot` |  | | Create a volume of type `sbs_volume` from a snapshot     | `base_snapshot`, `name`, `volume_type` | `size`, `boot` |  | | Create an empty volume      | `name`, `volume_type`, `size` | `boot` |  | | Attach an existing volume (`l_ssd`)  | `id` | `boot` |  | | Attach an existing volume of type `sbs_volume`   | `id`, `volume_type` | `boot` |  |   <Message type=\"note\"> This information is designed to help you correctly configure the `volumes` object when using the [Create an Instance](#path-instances-create-an-instance) or [Update an Instance](#path-instances-update-an-instance) methods. </Message>   ## Going further  For more help using Scaleway Instances, check out the following resources: - Our [main documentation](https://www.scaleway.com/en/docs/instances/) - The #instance channel on our [Slack Community](https://www.scaleway.com/en/docs/tutorials/scaleway-slack-community/) - Our [support ticketing system](https://www.scaleway.com/en/docs/account/how-to/open-a-support-ticket/).
 *
 * The version of the OpenAPI document: v1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.instance

import com.github.plokhotnyuk.jsoniter_scala.core.{JsonValueCodec, WriterConfig, readFromString, writeToString}
import com.github.plokhotnyuk.jsoniter_scala.macros.JsonCodecMaker
import sttp.model.Uri.QuerySegment

/** A parameter value after encoding, before a style lays it out on the wire. */
enum ParamValue:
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

  private val stringCodec: JsonValueCodec[String] = JsonCodecMaker.make

  /** An enum's value as it appears in JSON, without the quotes of a JSON string. */
  def enumWireValue[T: JsonValueCodec](v: T): String = unquoted(writeToString(v))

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

  private def plain(s: String): String =
    if s.indexOf('E') < 0 then s else java.math.BigDecimal(s).stripTrailingZeros.toPlainString

  def expectSingle(v: ParamValue, where: String): String = v match
    case Scalar(s) => s
    case other     => throw IllegalArgumentException(s"$where: expected a single value, got $other")

  /** Single-valued fields, absent ones dropped. */
  private def flatFields(where: String, fs: Seq[(String, ParamValue)]): Seq[(String, String)] =
    fs.collect {
      case (k, Scalar(s)) => k -> s
      case (k, other) if other != Absent =>
        throw IllegalArgumentException(s"$where.$k: expected a single value, got $other")
    }

  /** Exploded: `k=v` pairs joined by pairSep; otherwise `k,v,k,v`, as RFC 6570 lists them. */
  private def joinPairs(
      kvs: Seq[(String, String)], explode: Boolean, keyValueSep: String, pairSep: String): String =
    if explode then kvs.map((k, s) => s"$k$keyValueSep$s").mkString(pairSep)
    else kvs.flatMap((k, s) => Seq(k, s)).mkString(",")

  /** One query or form entry: a single value, or items joined by a delimiter. Kept apart so
    * a query can escape a delimiter inside an item but not the one between items.
    */
  private enum EntryValue:
    case Single(value: String)
    case Delimited(items: Seq[String], delimiter: String)

  private def entries(
      name: String, v: ParamValue, format: FormStyleFormat, explode: Boolean): Seq[(String, EntryValue)] =
    v match
      case Absent                  => Seq.empty
      case Scalar(s)               => Seq(name -> EntryValue.Single(s))
      case Items(xs) if xs.isEmpty => Seq.empty
      case Items(xs) if explode    => xs.map(name -> EntryValue.Single(_))
      case Items(xs)               => Seq(name -> EntryValue.Delimited(xs, delimiter(format)))
      case Fields(fs) if format == FormStyleFormat.DEEPOBJECT =>
        deepObjectEntries(name, fs).map((k, s) => k -> EntryValue.Single(s))
      case Fields(fs) if explode   => explodedEntries(fs)
      case Fields(fs) =>
        val kvs = flatFields(name, fs)
        if kvs.isEmpty then Seq.empty
        else Seq(name -> EntryValue.Delimited(kvs.flatMap((k, s) => Seq(k, s)), delimiter(format)))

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

  private def delimiter(format: FormStyleFormat): String = format match
    case FormStyleFormat.SPACEDELIMITED => " "
    case FormStyleFormat.PIPEDELIMITED  => "|"
    case _                              => ","

  /** RFC 6570 expansion, which OAS uses for every style, with allowReserved=false (the
    * default): every character but RFC 3986's unreserved ones is percent-encoded, a space as
    * `%20`. So a literal `,` `.` `;` `=` `|` can only be a style's own delimiter, never part of
    * a value.
    */
  private def pctEncode(s: String): String = pctEncodeExcept(s, "-._~", keepEscapes = false)

  /** Percent-encodes the UTF-8 bytes of `s`, but for ASCII letters, digits, the characters of
    * `kept` and, with keepEscapes, `%XX` escapes that are there already. A value that needs no
    * escape is returned as it is.
    */
  private def pctEncodeExcept(s: String, kept: String, keepEscapes: Boolean): String =
    def isKept(c: Int) =
      (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || kept.indexOf(c) >= 0
    var unescapedLength = 0
    while unescapedLength < s.length && isKept(s.charAt(unescapedLength)) do unescapedLength += 1
    if unescapedLength == s.length then s
    else
      // the characters before `unescapedLength` are ASCII: one byte each, at the same index
      val bytes = s.getBytes(java.nio.charset.StandardCharsets.UTF_8)
      def isHex(i: Int) = i < bytes.length && Character.digit(bytes(i).toChar, 16) >= 0
      val b = new java.lang.StringBuilder(bytes.length + 16).append(s, 0, unescapedLength)
      var i = unescapedLength
      while i < bytes.length do
        val c = bytes(i) & 0xff
        if isKept(c) || (keepEscapes && c == '%' && isHex(i + 1) && isHex(i + 2)) then b.append(c.toChar)
        else b.append('%').append(hexDigits.charAt(c >> 4)).append(hexDigits.charAt(c & 0xf))
        i += 1
      b.toString

  private val hexDigits = "0123456789ABCDEF"

  /** allowReserved=true: RFC 6570 reserved expansion. RFC 3986's reserved characters and existing
    * `%XX` escapes pass through unchanged; everything else is encoded as by pctEncode. Only the
    * caller knows which reserved characters are data: OpenAPI leaves it to them to escape those
    * that a query does not allow (`#` `[` `]`) or gives a meaning (`&` `=` `+`), e.g. as `%23`.
    */
  private def pctEncodeAllowingReserved(s: String): String =
    pctEncodeExcept(s, "-._~:/?#[]@!$&'()*+,;=", keepEscapes = true)

  /** Query parameters. */
  def query(
      name: String, v: ParamValue, format: FormStyleFormat, explode: Boolean, allowReserved: Boolean = false
  ): Seq[QuerySegment] =
    val encode: String => String = if allowReserved then pctEncodeAllowingReserved else pctEncode
    entries(name, v, format, explode).map {
      case (k, EntryValue.Single(s))           => keyValue(k, encode(s))
      case (k, EntryValue.Delimited(items, d)) =>
        val sep = if d == "," then d else pctEncode(d)
        keyValue(k, items.map(encode).mkString(sep))
    }

  /** A query entry whose value is already encoded. The name is encoded like a value, so a
    * space in it is `%20` too, not sttp's `+`.
    */
  private def keyValue(name: String, encodedValue: String): QuerySegment =
    QuerySegment.KeyValue(pctEncode(name), encodedValue, keyEncoding = identity, valueEncoding = identity)

  /** A query parameter with `content: application/json`: the value as JSON, or nothing. */
  def queryJson(name: String, json: Option[String]): Seq[QuerySegment] =
    json.toSeq.map(j => keyValue(name, pctEncode(j)))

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

  /** An application/x-www-form-urlencoded body: its fields are encoded already, as in a query. */
  def urlencodedBody(fields: Seq[QuerySegment]): String =
    fields.collect { case QuerySegment.KeyValue(name, value, _, _) => s"$name=$value" }.mkString("&")

  /** Fields of a multipart body. */
  def multipart(name: String, v: ParamValue, format: FormStyleFormat, explode: Boolean): Seq[(String, String)] =
    entries(name, v, format, explode).map {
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

  private def pctEncodeValue(v: ParamValue, encode: String => String = pctEncode): ParamValue = v match
    case Scalar(s)  => Scalar(encode(s))
    case Items(xs)  => Items(xs.map(encode))
    case Fields(fs) => Fields(fs.map((k, x) => encode(k) -> pctEncodeValue(x, encode)))
    case Absent     => Absent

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
  def path(rawName: String, v: ParamValue, style: PathStyleFormat, explode: Boolean): String =
    val name = pctEncode(rawName)
    (style, pctEncodeValue(v, pctEncodePath)) match
      case (_, Absent)                          => ""
      case (_, Items(xs)) if xs.isEmpty         => ""
      case (PathStyleFormat.SIMPLE, Scalar(s))  => s
      case (PathStyleFormat.LABEL, Scalar(s))   => s".$s"
      case (PathStyleFormat.MATRIX, Scalar("")) => s";$name"
      case (PathStyleFormat.MATRIX, Scalar(s))  => s";$name=$s"
      case (PathStyleFormat.SIMPLE, Items(xs))  => xs.mkString(",")
      case (PathStyleFormat.LABEL, Items(xs))   => xs.mkString(".", if explode then "." else ",", "")
      case (PathStyleFormat.MATRIX, Items(xs))  =>
        if explode then xs.map(s => s";$name=$s").mkString else xs.mkString(s";$name=", ",", "")
      case (_, Fields(fs)) =>
        val kvs = flatFields(name, fs)
        if kvs.isEmpty then ""
        else style match
          case PathStyleFormat.SIMPLE => joinPairs(kvs, explode, "=", ",")
          case PathStyleFormat.LABEL  => "." + joinPairs(kvs, explode, "=", ".")
          case PathStyleFormat.MATRIX =>
            if explode then kvs.map((k, s) => s";$k=$s").mkString else s";$name=" + joinPairs(kvs, explode, "", "")

  /** Cookie parameters. Their default style, and the only one the parser reads, is `form`: values
    * are percent-encoded as RFC 6570 does (OAS 3.2.0: `greeting=Hello%2C%20world%21`). With
    * explode=true each array item or object property is its own cookie (`color=blue; color=black`),
    * otherwise they are joined with commas into one.
    */
  def cookie(name: String, v: ParamValue, explode: Boolean): Seq[(String, String)] =
    pctEncodeValue(v) match
      case Absent                  => Seq.empty
      case Scalar(s)               => Seq(name -> s)
      case Items(xs) if xs.isEmpty => Seq.empty
      case Items(xs) if explode    => xs.map(name -> _)
      case Items(xs)               => Seq(name -> xs.mkString(","))
      case Fields(fs) =>
        val kvs = flatFields(name, fs)
        if kvs.isEmpty then Seq.empty
        else if explode then kvs
        else Seq(name -> joinPairs(kvs, explode = false, "", ""))
