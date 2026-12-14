/**
 * VPC API
 * VPC allows you to build your own **V**irtual **P**rivate **C**loud on top of Scaleway’s shared public cloud.   VPC currently comprises the regional Private Networks product. Layer 2 regional Private Networks sit inside the layer 3 VPC. Private Networks allows Scaleway resources (Instances, Load Balancers, Managed Databases etc.) within a single region to be interconnected through a dedicated, private, and flexible [L2 network](https://en.wikipedia.org/wiki/Data_link_layer).  You can add as many resources to your networks as you want, and add up to eight (8) different networks per resource. This allows you to run services isolated from the public internet and expose them to the rest of your infrastructure without worrying about public network filtering.   <Message type=\"note\"> VPC v2 is now in **General Availability**.  </Message>  <Message type=\"tip\"> Check out our [IPAM API](https://www.scaleway.com/en/developers/api/ipam/) to facilitate the management of IP addresses across your different Scaleway resources. </Message>   ## Concepts  Refer to our [dedicated concepts page](https://www.scaleway.com/en/docs/vpc/concepts/) to find definitions of all concepts and terminology related to VPC.     ## Quickstart  1. **Configure your environment variables**      <Message type=\"note\">     This is an optional step that seeks to simplify your usage of the API. See the [Technical information](#technical-information) section below for help choosing an Availability Zone and Region. You can find your Project ID in the [Scaleway console](https://console.scaleway.com/project/settings).     </Message>      ```bash     export SCW_SECRET_KEY=\"<API secret key>\"     export SCW_DEFAULT_REGION=\"<Scaleway region>\"     export SCW_DEFAULT_ZONE=\"<Scaleway Availability Zone>\"     export SCW_PROJECT_ID=\"<Scaleway Project ID>\"     ```  2. **Create a Private Network**. Run the following command to create a Private Network. You can customize the details in the payload (name, tags etc.) to your needs.      ```bash     curl -X POST \\         -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\         -H \"Content-Type: application/json\" \\         \"https://api.scaleway.com/vpc/v2/regions/$SCW_DEFAULT_REGION/private-networks\" \\         -d '{             \"name\": \"My new Private Network\",             \"project_id\": \"'\"$SCW_PROJECT_ID\"'\",              \"tags\": [\"test\", \"dev\"]         }'     ```      <Message type=\"tip\">     Keep the `id` field of the response: it is your Private Network ID, and is useable across all Scaleway products that support Private Networks. It may be useful to you to export the Private Network ID as a new environment variable `export PN_ID=\"<Your Private Network ID>`     </Message>      <Message type=\"tip\">     If you create a Private Network without specifying a VPC to create it in, the behavior depends on when you created your Scaleway Project. [Find out more](https://www.scaleway.com/en/docs/vpc/concepts/#default-vpc)     </Message>  3. **Attach a resource to your Private Network**. Each Scaleway product has its own API to interact with Private Networks. To attach an Instance, Managed Database, Elastic Metal server, Load Balancer or Public Gateway to your Private Network, see instructions in the documentation of the relevant product API. Here, we take the example of an Instance.      Use the following call to attach an Instance to your Private Network. Ensure you replace `<Instance ID>` with the ID of your Instance, and `<Private Network ID>` with the ID of your Private Network. Note that the Instance must be in an Availability Zone that is part of the region of your Private Network.      ```bash     curl -X POST \\         -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\         -H \"Content-Type: application/json\" \\         \"https://api.scaleway.com/instance/v1/zones/$SCW_DEFAULT_ZONE/servers/<Instance ID>/private_nics\" \\         -d '{\"private_network_id\": \"<Private Network ID>\"}'     ```      <Message type=\"tip\">     Keep the `id` field of the response: it is your Private NIC ID. It may be useful to you to export     the Private NIC ID as a new environment variable `export NIC_ID=\"<Your Private NIC ID>`.     </Message>      <Message type=\"tip\">     Keep the `mac_address` field of the response, as it will allow you to identify the Private NIC inside your Instance. If successful, a new network interface will appear inside your Instance, ready to be configured to transmit traffic to other Instances of the same network, with the MAC address returned by the API call.     </Message>  4. **Confirm that the network interface has been plugged in**. To do this, connect to your Instance and run `dmseg`. You should see an output similar to the following:      ```bash     [1579004.592869] pci 0000:00:05.0: [1af4:1000] type 00 class 0x020000     [1579004.594835] pci 0000:00:05.0: reg 0x10: [io  0x0000-0x003f]     [1579004.596715] pci 0000:00:05.0: reg 0x14: [mem 0x00000000-0x00000fff]     [1579004.598732] pci 0000:00:05.0: reg 0x20: [mem 0x00000000-0x00003fff 64bit pref]     [1579004.600765] pci 0000:00:05.0: reg 0x30: [mem 0x00000000-0x0007ffff pref]     [1579004.603819] pci 0000:00:05.0: BAR 6: assigned [mem 0xc0100000-0xc017ffff pref]     [1579004.604582] pci 0000:00:05.0: BAR 4: assigned [mem 0x100000c000-0x100000ffff 64bit pref]     [1579004.605555] pci 0000:00:05.0: BAR 1: assigned [mem 0xc0003000-0xc0003fff]     [1579004.606383] pci 0000:00:05.0: BAR 0: assigned [io  0x1000-0x103f]     [1579004.607212] virtio-pci 0000:00:05.0: enabling device (0000 -> 0003)     [1579004.625149] PCI Interrupt Link [LNKA] enabled at IRQ 11     [1579004.644930] virtio_net virtio3 ens5: renamed from eth0     ```  5. **Confirm the presence of the network interface, and confirm its name if several networks are plugged into your Instance**. To do this, run `ip -br link`. You should see an output similar to the following:      ```bash     lo               UNKNOWN        00:00:00:00:00:00 <LOOPBACK,UP,LOWER_UP>     ens2             UP             de:1c:94:44:d0:04 <BROADCAST,MULTICAST,UP,LOWER_UP>     ens5             DOWN           02:00:00:00:00:31 <BROADCAST,MULTICAST>     ens6             DOWN           02:00:00:00:01:5b <BROADCAST,MULTICAST>     ens7             DOWN           02:00:00:00:01:5e <BROADCAST,MULTICAST>     ```  6. **Configure the Instance's IP address**. DHCP is activated by default on new Private Networks, and automatically assigns IP addresses to resources on the network. If you have an older Private Network, [check whether DHCP is activated](https://www.scaleway.com/en/docs/vpc/reference-content/vpc-migration/) and either activate DHCP for automatic IP configuration, or [manually configure](https://www.scaleway.com/en/docs/instances/reference-content/manual-configuration-private-ips/) the network interface on your Instance if necessary.   7. **Delete your Private NIC**, which equates to unplugging your Instance from the Private Network. Use the following call. Ensure you replace `<Instance ID>` with the ID of your Instance, `<Private Network ID>` with the ID of your Private Network, and `<NIC ID>` with the ID of your Private NIC.      ```bash     curl -X DELETE \\         -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\         -H \"Content-Type: application/json\" \\         \"https://api.scaleway.com/instance/v1/zones/$SCW_DEFAULT_ZONE/servers/<Instance ID>/private_nics/<NIC ID>\"     ```      The network interface disappears from your Instance.  8. **Delete your Private Network**. Use the following call. Ensure you replace `<Private Network ID>` with the ID of your Private Network.      ```bash     curl -X DELETE \\         -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\         -H \"Content-Type: application/json\" \\         \"https://api.scaleway.com/vpc/v2/regions/$SCW_DEFAULT_REGION/private-networks/<Private Network ID>\"     ```      <Message type=\"note\">     Private Networks must be empty to be deleted. Ensure you have detached all resources and deleted all reserved IPs from your network prior to deletion.     </Message>         <Message type=\"requirement\">     - You have a [Scaleway account](https://console.scaleway.com/)     - You have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page     - You have [installed `curl`](https://curl.se/download.html)     </Message>       ## Technical information  VPC and Private Networks are available in the Paris, Amsterdam and Warsaw regions, which are represented by the following path parameters:  * `fr-par` * `it-mil` * `nl-ams` * `pl-waw`  ## Technical limitations  The following limitations apply to Scaleway VPC:  - Up to 250 resources can be attached to a Private Network. - A resource can be attached to up to 8 Private Networks. - The following resource types can be attached to a Private Network:     - Instances     - Elastic Metal servers     - Apple silicon     - Managed Inference     - Load Balancers     - Public Gateways     - Managed Databases for PostgreSQL and MySQL     - Managed Databases for Redis (only at the time of resource creation)     - Kubernetes Kapsule (only at the time of resource creation) - The MAC address of an Instance in a Private Network cannot be changed. - Broadcast and multicast traffic, while supported, are heavily rate-limited.  ## Going further  For more help using Scaleway VPC and Private Networks, check out the following resources: - Our [main documentation](https://www.scaleway.com/en/docs/vpc/) - The #virtual-private-cloud channel on our [Slack Community](https://www.scaleway.com/en/docs/tutorials/scaleway-slack-community/) - Our [support ticketing system](https://www.scaleway.com/en/docs/account/how-to/open-a-support-ticket/).
 *
 * The version of the OpenAPI document: v2
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.vpc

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
