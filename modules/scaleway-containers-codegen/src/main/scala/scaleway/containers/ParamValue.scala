/**
 * Serverless Containers API
 * Scaleway Serverless Containers is a «Container As A Service» product which gives users the ability to deploy atomic serverless workloads and only pay for resources used while containers are running.  It provides many advantages, such as:  - Containers are only executed when an event is triggered, which allows users to save money while code is not running - Auto-Scalability:   - Automated `Scaling up and down` based on user configuration (e.g. min: 0, max: 100 replicas of my container).   - Automated `Scaling to zero` when a container is not executed, which is cost-effective for the user and saves computing resources for the cloud provider. - Endpoint-only scaling  ### Serverless Framework  This page explains how to use the Scaleway Containers API, including a quickstart and the full API documentation. However, you may prefer to use the [Serverless Framework plugin](https://github.com/scaleway/serverless-scaleway-functions) enabling users to deploy their serverless workloads much more easily with a single `serverless deploy` command.  If what you are looking for is an easy way to deploy your code, you may prefer Serverless Framework.  Below, you will find a step-by-step guide on how to create a `namespace`, configure and deploy `containers`, and trigger your `containers` via HTTP and CRON.  ## Concepts  Refer to our [dedicated concepts page](https://www.scaleway.com/en/docs/serverless/containers/concepts/) to find definitions of the different terms referring to Serverless Containers. ## Quickstart     1. Configure your environment variables.     ```bash     export $SCW_SECRET_KEY=\"<Secret key of your token>\"     export SCW_DEFAULT_REGION=\"<Choose your location (pl-waw/nl-ams/fr-par)>\"     export SCW_PROJECT_ID=\"<Your Project ID>\"     ```     <Message type=\"tip\">       This is an optional step that seeks to simplify your usage of the Serverless Containers API. See [Regions](#availability-zones) below for help choosing a region. You can find your Project ID in the [Scaleway console](https://console.scaleway.com/Project/settings).     </Message>  2. Set the name for your namespace and configure your Project ID:     ```bash     curl -X POST \"https://api.scaleway.com/containers/v1beta1/regions/$SCW_DEFAULT_REGION/namespaces\" \\       -H \"accept: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       -H \"Content-Type: application/json\" \\       -d \"{           \\\"name\\\": \\\"your-namespace-name\\\", \\           \\\"project_id\\\": \\\"$SCW_PROJECT_ID\\\", \\           \\\"environment_variables\\\": {\\\"YOUR_VARIABLE\\\": \\\"content\\\"} \\           }\"     ```  3. **Copy the response's `id` field**, you will need it for the next steps. For the sake of simplicity, we will save the ID to a variable, which will be used in the following examples:     ```bash     export NAMESPACE_ID=\"<your namespace id>\"     ```     <Message type=\"note\">       We suppose you already have a working image here. It can be anything which listens on a env variable \\$PORT variable. Note that we run your container as user 1000, not root, so it must be runnable under these conditions.       For more information on how to push your image, refer to the [Container Registry documentation](https://www.scaleway.com/developers/api/registry/).     </Message>  4. **Edit the POST request payload** to use in the next step to create an Elastic Metal server. Modify the values in the example according to your requirements, using the information in the payload values section to help. For container resource criteria and default values, please refer to the [Containers Limitation documentation](https://www.scaleway.com/en/docs/serverless/containers/reference-content/containers-limitations/).     ```json     {       \"namespace_id\": \"string\",       \"name\": \"string\",       \"environment_variables\": {         \"<key>\": \"string\"       },       \"min_scale\": \"integer\",       \"max_scale\": \"integer\",       \"memory_limit\": \"integer\",       \"cpu_limit\": \"integer\",       \"timeout\": \"integer\",       \"privacy\": \"unknown_privacy\",       \"description\": \"string\",       \"registry_image\": \"string\",       \"max_concurrency\": \"integer\",       \"protocol\": \"unknown_protocol\",       \"port\": \"integer\",       \"secret_environment_variables\": [         {           \"key\": \"string\",           \"value\": \"string\"         }       ],       \"http_option\": \"enabled\"     }     ```      | Parameter        | Description                                                        |     | :--------------- | :----------------------------------------------------------------- |     | `region` | The region you want to target. Possible values are fr-par, nl-ams and pl-waw. |     | `namespace_id`| UUID of the namespace the container belongs to. |     | `name`| Name of the container. |     | `environment_variables` | **NULLABLE** Environment variables of the container. |     | `min_scale` | **NULLABLE** Minimum number of instances to scale the container to. |     | `max_scale` | **NULLABLE** Maximum number of instances to scale the container to. |     | `memory_limit`| **NULLABLE** Memory limit of the container in MiB. |     | `cpu_limit`| **NULLABLE** CPU limit of the container in mvCPU. |     | `timeout` | **NULLABLE** Request processing time limit for the container. (in seconds). |     | `privacy` | Privacy setting of the container. |     | `description` | **NULLABLE** Description of the container. |     | `registry_image`| **NULLABLE** Name of the registry image (e.g. \"rg.fr-par.scw.cloud/something/image:tag\"). |     | `max_concurrency` | **NULLABLE** Number of maximum concurrent executions of the container. |     | `protocol` | Protocol the container uses. Possible values are unknown_protocol, http1 and h2c. The default value is unknown_protocol. |     | `port` | **NULLABLE** Port the container listens on. |     | `secret_environment_variables` | Secret environment variables of the container. |     | `http_option` | Configure how HTTP and HTTPS requests are handled. Possible values:<br /> - `redirected`: Responds to HTTP request with a 301 redirect to ask the clients to use HTTPS.<br /> - `enabled`: Serve both HTTP and HTTPS traffic. |      <Message type=\"important\">       All parameters are `required`, except for those marked as nullable.     </Message>  5.  Run the following command to create your container. Make sure you include the payload you edited in the previous step.     ```bash     export REGISTRY_IMAGE=\"rg.fr-par.scw.cloud/myregistrynamespace/mycontainer:latest\"     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"https://api.scaleway.com/containers/v1beta1/regions/$SCW_DEFAULT_REGION/containers\" \\       -d \"{           \"name\": MyContainer, \\           \"registry_image\": \"$REGISTRY_IMAGE\", \\           \"namespace_id\": \"$NAMESPACE_ID\", \\           \"memory_limit\": 300, \\           \"cpu_limit\": 200, \\           \"min_scale\": 0, \\           \"max_scale\": 20 \\           }\"     ```  6. Run the following command to deploy your container:     ```bash     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"https://api.scaleway.com/containers/v1beta1/regions/$SCW_DEFAULT_REGION/containers/$CONTAINER_ID/deploy\" \\       -d \"{}\"     ```  7. Run the following command to trigger your container.     ```bash     curl -X GET \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"https://api.scaleway.com/containers/v1beta1/regions/$SCW_DEFAULT_REGION/containers/$CONTAINER_ID\"     export CONTAINER_ENDPOINT=\"<endpoint>\"     curl -X GET \"$CONTAINER_ENDPOINT\"     ```  8. (optional) Connect to your Cockpit (Serverless Containers Logs dashboard) to see your logs: https://www.scaleway.com/en/docs/observability/cockpit/how-to/access-grafana-and-managed-dashboards/.  9. (optional) Use the following call to destroy a namespace (along with all containers and crons):     ```bash     curl -s \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       -X DELETE \"https://api.scaleway.com/containers/v1beta1/regions/$SCW_DEFAULT_REGION/namespaces/$NAMESPACE_ID\"     ```   <Message type=\"requirement\">   To perform the following steps, you must first ensure that:   - You have a [Scaleway account](https://console.scaleway.com/)   - You have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page   - You have [installed `curl`](https://curl.se/download.html)   - You have [installed `jq`](https://stedolan.github.io/jq/) to improve readability of the API outputs </Message>   ## Technical information  A **Container** in Scaleway Containers consists of multiple components:  - **Environment variables**: Users may configure specific environment variables (Database host/credentials for example) which are safely encrypted in our Database, and will be mounted inside your containers. **Note** that environment variables set at `namespace` level will also be mounted (in every container). Environment variables written at `container` level override the ones set at `namespace` level (if two of them bear the same name for example). - **Docker image**: A Docker image contains all the elements required to run your software: code, a runtime environment, tools, scripts, libraries, etc. - **Resources**: Users may decide how much computing resource to allocate to each container -> `Memory Limit` (in MB). We will then allocate the right amount of `CPU` based on Memory Limit choice. The right choice for your container's resources is very important, as you will be billed based on compute usage over time and the number of Containers executions.  ### Product features - Fully isolated environments - Scaling to zero (saves money and computing resources while the code is not executed) - High Availability and scalability (automated and configurable, each container may scale automatically according to incoming workloads) - Multiple event sources:   - HTTP (request on our gateway will execute the container)   - CRON (time-based job, runs according to configurable cron schedule) - Integrated to the Scaleway Container Registry product:   - Deploy any docker image from one of your registry namespace - Flexible resources: you can choose values separately for your memory and CPU within a range in respect with maximum and minimum allowed values in [Containers Limitation documentation](https://www.scaleway.com/en/docs/serverless/containers/reference-content/containers-limitations/).  ### Regions  Serverless Containers is available in the Paris, Amsterdam and Warsaw regions, which are represented by the following path parameters:  * `fr-par` * `nl-ams` * `pl-waw`  ### CRON  A `CRON` is a type of event which triggers a Scaleway Container: it is an `add-on` to your container.  CRONs inside Scaleway Containers have the following properties:  - `schedule`: UNIX Formatted CRON schedule. Your container will be executed based on this schedule. For example, `5 4 * * 0` means \"execute my container at 04:05 AM every Sunday\" (see this [page from Ubuntu's official documentation](https://doc.ubuntu-fr.org/cron)). The timezone is UTC+0. - `args`: JSON object passed to your container. You can use this property to define data that will be passed to your container's `event.body` object. For Containers, you might handle these arguments as the HTTP request's body.  Under the hood, CRON Triggers are [Kubernetes JOBs](https://kubernetes.io/docs/concepts/workloads/controllers/jobs-run-to-completion/) sending HTTP POST requests to your container.  ### Authentication  By default new containers are `public` meaning that no credentials are required to invoke them.  A container can be `private` or `public`. This can be configured through the `privacy` parameter.  Calling a `private` container without authentication will return HTTP code `403`.  ### Logs  Containers logs are sent to the project's [Cockpit](https://www.scaleway.com/en/developers/api/cockpit/regional-api/).  The **Serverless Containers Logs** dashboard in Grafana can be used to see containers logs. More complex queries can be done using the \"Explore\" section of Grafana, and LogQL queries:  ```logql {resource_type=\"serverless_container\"} ```  Additionally, the loki endpoint (`https://logs.cockpit.fr-par.scw.cloud`) can be used to query programmatically the containers logs using a [token](https://www.scaleway.com/en/docs/observability/cockpit/how-to/create-token/).  ## Going further  For more help using Scaleway Serverless containers, check out the following resources:  * Our [main documentation](https://www.scaleway.com/en/docs/serverless/containers/) * The #serverless-containers channel on our [Slack Community](https://www.scaleway.com/en/docs/tutorials/scaleway-slack-community/) * Our [support ticketing system](https://www.scaleway.com/en/docs/console/account/how-to/open-a-support-ticket/).
 *
 * The version of the OpenAPI document: v1beta1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.containers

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
