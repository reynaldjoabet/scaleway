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