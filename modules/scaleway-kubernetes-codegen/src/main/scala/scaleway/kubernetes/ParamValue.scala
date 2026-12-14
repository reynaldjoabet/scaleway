/**
 * Kubernetes API
 * Kubernetes is an open-source platform that enables developers to manage their containerized applications. Scaleway Kubernetes Kapsule and Kosmos are powerful tools to help you manage your containerized workloads and services.  They both provide a managed environment for creating, configuring, and running clusters of pre-configured machines.  The primary difference between Kapsule and Kosmos is that Kapsule clusters are composed solely of Scaleway Instances. In contrast, Kosmos is a managed Multi-Cloud Kubernetes Engine that allows you to connect Instances and virtual or dedicated servers from any cloud provider to a single managed Control-Plane.  ## Concepts  Refer to our [dedicated concepts page](https://www.scaleway.com/en/docs/kubernetes/concepts/) to find definitions of all Kubetnetes-related terminology.  ## Quickstart     1. Configure your environment variables. Note: This is an optional step that seeks to simplify your usage of the Kapsule and Kosmos API.     ```bash     export SCW_ACCESS_KEY=\"<API access key>\"     export SCW_SECRET_KEY=\"<API secret key>\"     export SCW_REGION=\"<Scaleway service region>\"     export SCW_PROJECT_ID=\"<Scaleway Project ID>\"     export SCW_PRIVATE_NETWORK_ID=\"<Scaleway Private Network ID>\"     ```  2. Edit the POST request payload you will use to create your Kubernetes cluster. Replace the parameters in the following example:     ```json     {       \"project_id\": \"$SCW_PROJECT_ID\",       \"private_network_id\": \"$SCW_PRIVATE_NETWORK_ID\",       \"type\": \"string\",       \"name\": \"string\",       \"description\": \"string\",       \"tags\": [         \"string\"       ],       \"version\": \"string\",       \"cni\": \"unknown_cni\",       \"pools\": [         {           \"name\": \"string\",           \"node_type\": \"string\",           \"size\": \"integer\",           \"tags\": [             \"string\"           ],           \"zone\": \"string\",           \"root_volume_type\": \"default_volume_type\",           \"root_volume_size\": \"integer\"         }       ]     }     ```      | Parameter                | Description                                                        |     | :----------------------- | :----------------------------------------------------------------- |     | `project_id`             | The ID of the Project you want to create your Kubernetes cluster in. To find your Project ID you can consult the [Scaleway console](https://console.scaleway.com/project/settings). |     | `type`                   | The type of the cluster (possible values are `kapsule`, `multicloud`, `kapsule-dedicated-X`, `multicloud-dedicated-X` - `X` can be `4`, `8` or `16`). |     | `name`                   | **REQUIRED** Name of the cluster. |     | `description`            | Description of the cluster. |     | `tags`                   | Tags associated with the cluster. |     | `version`                | **REQUIRED** Kubernetes version of the cluster. |     | `cni`                    | **REQUIRED** Container Network Interface (CNI) plugin that will run on the cluster. The default value is `unknown_cni`. (possible values are `cilium`, `cilium_native`, `calico` for `kapsule` and `kilo` for `multicloud`) |     | `pools`                  | Pools to be created along with the cluster. |     | `pools.name`             | **REQUIRED** Name of the pool. |     | `pools.node-type`        | **REQUIRED** The node type of the Scaleway Instance wanted for the pool. |     | `pools.size`             | **REQUIRED** The number of nodes in the pool. |     | `pools.tags`             | Tags associated with the pool. See [managing tags](https://www.scaleway.com/en/docs/kubernetes/api-cli/managing-tags). |     | `pools.zone`             | Availability zone in which the pools will be deployed in. |     | `pools.root_volume_type` | The root volume type. The default value is `default_volume_type`. |     | `pools.root_volume_size` | The system volume disk size in bytes. |     | `private_network_id`     | Private network ID for internal cluster communication. |  3. Create a Kapsule cluster and node pool by running the following command. Make sure you include the payload you edited in the previous step.     ```bash     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"Content-Type: application/json\" \\       \"https://api.scaleway.com/k8s/v1/regions/$SCW_REGION/clusters\" \\       -d \"{             \\\"project_id\\\": \\\"$SCW_PROJECT_ID\\\",             \\\"private_network_id\\\": \\\"$SCW_PRIVATE_NETWORK_ID\\\",             \\\"type\\\": \\\"kapsule\\\",             \\\"name\\\": \\\"MyFirstKapsuleCluster\\\",             \\\"description\\\": \\\"My first Kapsule Cluster\\\",             \\\"tags\\\": [               \\\"kapsule\\\",               \\\"kubernetes\\\"             ],             \\\"version\\\": \\\"1.31.2\\\",             \\\"cni\\\": \\\"unknown_cni\\\",             \\\"pools\\\": [               {                 \\\"name\\\": \\\"MyFirstKapsulePool\\\",                 \\\"node_type\\\": \\\"PLAY2-MICRO\\\",                 \\\"size\\\": \\\"2\\\",                 \\\"tags\\\": [                   \\\"pool\\\"                 ],                 \\\"zone\\\": \\\"fr-par-1\\\",                 \\\"root_volume_type\\\": \\\"default_volume_type\\\",                 \\\"root_volume_size\\\": \\\"20000000000\\\"               }             ]           }\"     ```  4. List your Kapsule clusters.     ```bash     curl -X GET \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       https://api.scaleway.com/k8s/v1/regions/$SCW_REGION/clusters     ```      You will see detailed information about your clusters.  5. Download the kubeconfig file for your cluster.     ```bash     curl -X GET \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       https://api.scaleway.com/k8s/v1/regions/$SCW_REGION/clusters/$SCW_CLUSTER_ID/kubeconfig     ```     <Message type=\"tip\">       Add `?dl=1` at the end of the URL to directly get the `base64`-decoded kubeconfig. If not, the kubeconfig will be `base64`-encoded.     </Message>  6. [Connect to your cluster](https://www.scaleway.com/en/docs/kubernetes/how-to/connect-cluster-kubectl) using kubectl.  7. Delete your cluster.     ```bash     curl -X GET -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" https://api.scaleway.com/k8s/v1/regions/$SCW_REGION/clusters/$SCW_CLUSTER_ID     ```   <Message type=\"requirement\"> To perform the following steps, you must first ensure that:   - you have an account and are logged into the [Scaleway console](https://console.scaleway.com/organization)   - you have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page.   - you have [installed `curl`](https://curl.se/download.html) </Message>   ## Technical information  Kubernetes Kapsule provides features such as: - Persistent Volume Claims (PVC) are available through Scaleway Block Volumes. - Pool autoscaling and autohealing is available. - Kubernetes auto upgrades features is available.  ### Regions  Scaleway's infrastructure is spread across different [regions and Availability Zones](https://www.scaleway.com/en/docs/account/reference-content/products-availability/).  Kubernetes Kapsule and Kosmos are available in the Paris, Amsterdam and Warsaw regions, which are represented by the following path parameters:  - `fr-par` - `nl-ams` - `pl-waw`  ### Versions  Kubernetes Kosmos and Kapsule supports at least the latest version of the last 3 major Kubernetes releases.  ## Technical limitations  The following limitations should be taken into account when using the Kubernetes API:  - The maximum number of pods per node is 110, as per the official k8s project recommendation (configurable). - The maximum number of volumes (PVC) per node is 15. - The maximum number of nodes per cluster varies from 150 to up to 500 (depending on the control plane tier). - [VPC Limitations](https://www.scaleway.com/en/docs/vpc/troubleshooting/vpc-limitations/) may restrict the number of nodes and loadbalancers. - Private network must not conflict with the 198.18.0.0/15 subnet. - Users cannot expose port 53 (DNS) to `hostPort` or in `hostNetwork` mode. - Security groups set to drop all inbound must have stateful group enabled. - Security groups must have ports `80` and `443` left open in outbound. - For Kosmos clusters **or** if ACLs are not activated (no network tab in console), ports `8132` and `6443` must also be opened. - Kilo CNI (kosmos nodes) also needs UDP port `51820` to be open.  The following limitations should be acknowledged, while Scaleway is actively working on planned solutions to address them:  - Dual Stack IPv4/IPv6 is not (yet) available. - Read Write Many / Read Only Many are not (yet) available. - Kubernetes control plane network access is managed by a Load Balancer located on `ZONE-1`. In the event of a global failure for this AZ, the Control Plane will be unreachable.  The following limitations should be taken into account when setting custom settings for Pod & Service CIDRs and DNS IP:  - Setting these may reduce the number of nodes and pods per nodes the cluster can handle. - The Pod and Service CIDRs must not conflict between them. - The Pod & Service CIDRs must not conflict with the Private Networks' subnets of the VPC attached to the cluster. - The Pod & Service CIDRs must not conflict with the routes set in the VPC attached to the cluster. - The Pod & Service CIDRs subnets must be part of the RFC 1918 and RFC 6598 (subnet included in: 10.0.0.0/8 or 172.16.0.0/12 or 192.168.0.0/16 or 100.64.0.0/10). - Mask /16 minimum for the Pod CIDR (not above 16) - Mask /24 minimum for the Service CIDR (not above 24) - The Service DNS IP must be included in the Service CIDR  ## Going further  For more help using Kubernetes Kapsule and Kosmos, check out the following resources: - Our [main documentation](https://www.scaleway.com/en/docs/kubernetes/) - The `#k8s` channel on our [Slack Community](https://www.scaleway.com/en/docs/tutorials/scaleway-slack-community/) - Our [support ticketing system](https://www.scaleway.com/en/docs/account/how-to/open-a-support-ticket/).
 *
 * The version of the OpenAPI document: v1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.kubernetes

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
