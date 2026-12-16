/**
 * Public Gateways API
 * Scaleway Public Gateways are building blocks for your infrastructure on Scaleway's public cloud. They sit at the border of Private Networks and provide access to/from other networks or the Internet. As well as this, Public Gateways offer a host of managed features and services to facilitate the management of resources in your Private Network, including NAT to map private IP addresses in the Private Network to the public IP address of the Public Gateway.   <Message type=\"tip\"> To create and manage your Private Networks, check out the [VPC API](https://www.scaleway.com/en/developers/api/vpc). </Message>   ## Concepts  Refer to our [dedicated concepts page](https://www.scaleway.com/en/docs/public-gateways/concepts/) to find definitions of all terminology related to Public Gateways, including NAT, SSH bastion and more.     ## Quickstart  1. Configure your environment variables.      <Message type=\"note\">     This is an optional step that seeks to simplify your usage of the Public Gateways API.     </Message>       ```bash     export SCW_SECRET_KEY=\"<API secret key>\"     export SCW_DEFAULT_ZONE=\"<Scaleway default Availability Zone>\"     export SCW_PROJECT_ID=\"<Scaleway Project ID>\"     ```  2. **Choose a Public Gateway type**: Public Gateways come in different shapes and sizes, with different network capabilities and pricing. When you create your Public Gateway, you need to include the required Public Gateway type in the request. Use the following call to get a list of available Public Gateway offer types and their details:      ```bash     curl -X GET \\         -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\         -H \"Content-Type: application/json\" \\         \"https://api.scaleway.com/vpc-gw/v2/zones/$SCW_DEFAULT_ZONE/gateway-types\"        ```  3. **Create a Public Gateway**: run the following command to create a Public Gateway. You can customize the details in the payload (name, description, tags, etc) to your needs: use the information below to adjust the payload as necessary.      ```bash     curl -X POST \\         -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\         -H \"Content-Type: application/json\" \\         \"https://api.scaleway.com/vpc-gw/v2/zones/$SCW_DEFAULT_ZONE/gateways\" \\         -d '{             \"type\": \"VPC-GW-S\",              \"name\": \"my-new-gateway\",             \"tags\": [\"my-first-tag\", \"my-second-tag\"],              \"project_id\": \"'\"$SCW_PROJECT_ID\"'\"             }'     ```      | Parameter       | Description                                         | Valid values                  |      |-----------------|-----------------------------------------------------|-------------------------------|     | type            | The type of Public Gateway (commercial offer type) to create. Use the Gateway Types endpoint to get a list of offer types. | Any valid offer type string, e.g. `VPC-GW-S` |     | name            | A name of your choice for the Public Gateway        | Any string containing only alphanumeric characters and dashes, e.g. `my-new-gateway`. |     | tags            | A list of tags to describe your Public Gateway. These can help you manage and filter your gateways. | A list of alphanumeric strings, e.g. `[\"my-first-tag`, `my-second-tag` |     | project_id      | The Scaleway Project ID to create the Public Gateway in. | A valid Scaleway Project ID, e.g. `f5fe13a0-b9c7-11ed-afa1-0242ac120002` |      **Note**: Further parameters are available, but for the purposes of this quickstart we have included only the essentials. See the `Create a Public Gateway` endpoint documentation below for full details of all possible parameters.  4. **Get a list of your Public Gateways**: run the following command to get a list of all your Public Gateways.      ```bash     curl -X GET \\         -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\         -H \"Content-Type: application/json\" \\         \"https://api.scaleway.com/vpc-gw/v2/zones/$SCW_DEFAULT_ZONE/gateways\"     ```  5. **Attach a Private Network to a Public Gateway**: run the following command to attach a Private Network to your Public Gateway, and make all the Gateway's services such as NAT available to the Private Network. You can customize the details in the payload to your needs: use the information below to adjust the payload as necessary.     <Message type=\"tip\">    If you haven't created a Private Network yet, see the [Private Networks](https://www/scaleway.com/en/developers/api/vpc/) documentation to learn how to do so. Ensure you retain the ID of the Private Network.    </Message>      ```bash     curl -X POST \\         -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\         -H \"Content-Type: application/json\" \\         \"https://api.scaleway.com/vpc-gw/v2/zones/$SCW_DEFAULT_ZONE/gateway-networks\" \\         -d '{             \"gateway_id\": \"b1b2edda-9364-422d-93f2-ad04e6a054dc\",              \"private_network_id\": \"548dbcc3-8b78-486f-a79a-c3f5a17642f9\",             \"enable_masquerade\": true         }'     ```      This configuration will set up the Public Gateway as a NAT gateway, masquerading traffic sent to it to the     outer internet to provide internet access to resources in the Private Network.      | Parameter       | Description                                         | Valid values                  |      |-----------------|-----------------------------------------------------|-------------------------------|     | gateway_id      | The Public Gateway ID of an existing Public Gateway | Any valid Public Gateway ID, e.g. `b1b2edda-9364-422d-93f2-ad04e6a054dc` |     | private_network_id    | The Private Network ID of an existing Private Network  | Any valid Private Network ID in the same Availability Zone as the Public Gateway, e.g. `548dbcc3-8b78-486f-a79a-c3f5a17642f9` |     | enable_masquerade     | Defines whether the gateway should masquerade traffic for the attached Private Network (i.e. whether to enable dynamic NAT) | A boolean value, e.g. `true` |      <Message type=\"note\">     Further parameters are available, but for the purposes of this quickstart we have included only the essentials. See the [Attach a gateway to a Private Network](#path-gateway-networks-attach-a-public-gateway-to-a-private-network) documentation below for full details of all possible parameters.     </Message>  6. **Delete a Public Gateway**: run the following call to delete your Public Gateway. Ensure that you replace `<PUBLIC-GATEWAY-ID>` in the URL with the ID of the Public Gateway you want to delete.      ```bash     curl -X DELETE \\         -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\         -H \"Content-Type: application/json\" \\         \"https://api.scaleway.com/vpc-gw/v2/zones/$SCW_DEFAULT_ZONE/gateways/<PUBLIC-GATEWAY-ID>\"     ```      The expected successful response is empty.           <Message type=\"requirement\">     - You have a [Scaleway account](https://console.scaleway.com/)     - You have [created an API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page     - You have [installed `curl`](https://curl.se/download.html)     </Message>       ## Technical limitations  The following limitations apply to Public Gateways:  - A maximum of eight (8) Private Networks can be plugged into a single Public Gateway - Note that the Public Gateway takes some time to start up, and actions on it are impossible unless it is in the `running` state. To check the current state of a Public Gateway, use the [Get a Public Gateway](#path-gateways-get-a-public-gateway) endpoint to get information for your gateway: the `status` field of the response will tell you if it is running or in another state. - For further information about Public Gateway limitations see our [dedicated documentation](https://www.scaleway.com/en/docs/public-gateways/troubleshooting/gw-limitations/).   ## Technical information  ### Availability Zones  Public Gateways can be deployed in the following Availability Zones:  | Name      | API ID                | |-----------|-----------------------| | Paris     | `fr-par-1` `fr-par-2` | | Milan     | `it-mil-1` | | Amsterdam | `nl-ams-1` `nl-ams-2` `nl-ams-3` | | Warsaw    | `pl-waw-1` `pl-waw-2` `pl-waw-3` |  The Scaleway Public Gateways API is a **zoned** API, meaning that each call must specify in its path parameters the Availability Zone for the resources concerned by the call.   ## Going further  For more help using Scaleway Public Gateways, check out the following resources: - Our [main documentation](https://www.scaleway.com/en/docs/public-gateways/) - The #public-gateway channel on our [Slack Community](https://www.scaleway.com/en/docs/tutorials/scaleway-slack-community/) - Our [support ticketing system](https://www.scaleway.com/en/docs/account/how-to/open-a-support-ticket/).
 *
 * The version of the OpenAPI document: v2
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.vpcgw

enum Authorization:
  case NoAuthorization
  case BasicAuth(username: String, password: String)
  case ApiKey(apiKey: String)
  case BearerToken(token: String)

enum ApiKeyLocation:
  case HEADER
  case COOKIE
  case QUERY
  case NOAPIKEY

/** The `style` of a parameter, or of a form or multipart field (OpenAPI 3.1, Style Values), with
  * the name the spec gives it. Which styles a location allows is checked when the client is
  * compiled, and again by ParamSerializer for a call written by hand.
  */
enum ParamStyle(val specName: String):
  case MATRIX         extends ParamStyle("matrix")
  case LABEL          extends ParamStyle("label")
  case FORM           extends ParamStyle("form")
  case SIMPLE         extends ParamStyle("simple")
  case SPACEDELIMITED extends ParamStyle("spaceDelimited")
  case PIPEDELIMITED  extends ParamStyle("pipeDelimited")
  case DEEPOBJECT     extends ParamStyle("deepObject")

object ParamStyle:
  /** The styles of a path parameter. */
  val inPath: Seq[ParamStyle] = Seq(MATRIX, LABEL, SIMPLE)
  /** The styles of a query parameter. */
  val inQuery: Seq[ParamStyle] = Seq(FORM, SPACEDELIMITED, PIPEDELIMITED, DEEPOBJECT)
  /** The styles of a form or multipart field: a query's (OpenAPI 3.1, Encoding Object). */
  val inFormField: Seq[ParamStyle] = inQuery

object Helpers:
  extension (request: sttp.client4.Request[?])
    /** An optional body: with None the request has no body, and no Content-Type either. */
    def optionalBody[T](value: Option[T])(withBody: (sttp.client4.Request[?], T) => sttp.client4.Request[?]): sttp.client4.Request[?] =
      value.fold(request)(withBody(request, _))

    /** Cookie parameters: with none to send there is no Cookie header, where sttp sends an empty one. */
    def addCookies(cookies: Seq[(String, String)]): sttp.client4.Request[?] =
      if cookies.isEmpty then request else request.cookies(cookies*)

    def auth(authConfig: Authorization, location: ApiKeyLocation = ApiKeyLocation.NOAPIKEY, keyParamName: String = ""): sttp.client4.Request[?] =
      authConfig match
        case Authorization.NoAuthorization => request
        case Authorization.BasicAuth(username, password) => request.auth.basic(username, password)
        case Authorization.BearerToken(token) => request.auth.bearer(token)
        case Authorization.ApiKey(apiKey) =>location match
          case ApiKeyLocation.HEADER => request.header(keyParamName, apiKey)
          case ApiKeyLocation.COOKIE => request.cookie(keyParamName, apiKey)
          // percent-encoded as every other query value is: a space as %20, not sttp's +
          case ApiKeyLocation.QUERY => request.copy(uri = request.uri.addQuerySegments(
            ParamSerializer.query(keyParamName, ParamValue.Scalar(apiKey), ParamStyle.FORM, true)))
          case ApiKeyLocation.NOAPIKEY => request  // since it can be called multiple times in request (when there are for example 2 auth methods) we want to make this call idempotent

  /** A text response that is one value, such as a date, an enum or `String | Int`: read as the JSON
    * it would be, a number or `true` as it is and any other text as a string.
    */
  def asPlainText[T: com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec]
      : sttp.client4.ResponseAs[Either[sttp.client4.ResponseException[String], T]] =
    import com.github.plokhotnyuk.jsoniter_scala.core.readFromString
    sttp.client4.asString.mapWithMetadata(sttp.client4.ResponseAs.deserializeRightWithError { (text: String) =>
      val quoted = ParamSerializer.quoted(text)
      val asItIs = if text.startsWith("\"") then None else scala.util.Try(readFromString[T](text)).toOption
      asItIs.map(Right(_)).getOrElse(scala.util.Try(readFromString[T](quoted)).toEither.left.map(e => Exception(e)))
    })

  /** A JSON request body, written straight to UTF-8 bytes. sttp's asJson writes a String, which
    * the backend then encodes to send: twice the time and several times the memory.
    */
  def jsonBody[T: com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec](value: T): sttp.client4.ByteArrayBody =
    sttp.client4.ByteArrayBody(com.github.plokhotnyuk.jsoniter_scala.core.writeToArray(value), sttp.model.MediaType.ApplicationJson)

  /** A JSON response, read from the body's bytes. sttp's asJson makes a String of them first,
    * which jsoniter then encodes back to UTF-8 to read: twice the time and memory. The results
    * are asJson's: an error status is an UnexpectedStatusCode with the body as text, JSON that
    * cannot be read a DeserializationException, and an empty or blank body (as String.trim sees
    * it) is `null` for an Option. A body in a charset other than UTF-8 is decoded as asJson does.
    * A charset the JVM does not know is a DeserializationException, not a thrown exception, with
    * the body shown as UTF-8; only an empty body, empty in any charset, is still `null` for an
    * Option (whether other bytes are blank depends on the charset).
    */
  def asJsonBody[T: com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec: sttp.client4.IsOption]
      : sttp.client4.ResponseAs[Either[sttp.client4.ResponseException[String], T]] =
    import com.github.plokhotnyuk.jsoniter_scala.core.{JsonReaderException, readFromArray, readFromString}
    import sttp.client4.ResponseException.{DeserializationException, UnexpectedStatusCode}
    import java.nio.charset.StandardCharsets.UTF_8
    sttp.client4.asByteArrayAlways.mapWithMetadata { (bytes, meta) =>
      val name = meta.contentType.flatMap(charsetOf).getOrElse("utf-8")
      // charsetOf lowercases
      val utf8 = name == "utf-8" || name == "utf8"
      // IllegalCharsetNameException or UnsupportedCharsetException
      var unknown: IllegalArgumentException | Null = null
      val charset =
        if utf8 then UTF_8
        else
          try java.nio.charset.Charset.forName(name)
          catch
            case e: IllegalArgumentException =>
              unknown = e
              UTF_8
      def text     = new String(bytes, charset)
      val isOption = summon[sttp.client4.IsOption[T]].isOption
      if !meta.isSuccess then Left(UnexpectedStatusCode(text, meta))
      else if unknown != null && !(isOption && bytes.isEmpty) then Left(DeserializationException(text, unknown.nn, meta))
      else
        try
          if utf8 then Right(if isOption && isBlank(bytes) then readFromString[T]("null") else readFromArray[T](bytes))
          else
            val decoded = text
            Right(readFromString[T](if isOption && decoded.trim.isEmpty then "null" else decoded))
        catch case e: JsonReaderException => Left(DeserializationException(text, e, meta))
    }.showAs("either(as string, as json)")

  /** The charset of a Content-Type, as sttp reads it: lowercase, unquoted, or None if there is
    * none. Found by scanning, not by splitting and lowercasing every part: a third of the time
    * and a fifth of the memory, on every response that names its charset.
    */
  private def charsetOf(contentType: String): Option[String] =
    var start = 0
    while start <= contentType.length do
      val semicolon = contentType.indexOf(';', start)
      val end       = if semicolon < 0 then contentType.length else semicolon
      var name      = start
      while name < end && contentType.charAt(name) <= ' ' do name += 1
      if isCharsetAt(contentType, name, end) then
        val value = contentType.substring(name + 8, end).trim
        if value.nonEmpty then
          val c        = value.toLowerCase(java.util.Locale.ROOT)
          val unquoted = if c.startsWith("\"") then c.substring(1) else c
          return Some(if unquoted.endsWith("\"") then unquoted.dropRight(1) else unquoted)
      start = end + 1
    None

  /** Whether `charset=`, in any ASCII case, starts at `i` and ends by `end`. */
  private def isCharsetAt(s: String, i: Int, end: Int): Boolean =
    val name = "charset="
    i + 8 <= end && {
      var k = 0
      while k < 8 && {
          val c = s.charAt(i + k)
          (if c >= 'A' && c <= 'Z' then (c + 32).toChar else c) == name.charAt(k)
        }
      do k += 1
      k == 8
    }

  /** Whether the bytes are all whitespace, as String.trim sees it: characters up to a space. */
  private def isBlank(bytes: Array[Byte]): Boolean =
    var i = 0
    while i < bytes.length && bytes(i) >= 0 && bytes(i) <= ' ' do i += 1
    i == bytes.length

  /** A multipart part from a value's JSON: an object, an array or null is sent as JSON, and a
    * single value as plain text, without the quotes of a JSON string.
    */
  def multipartValue(name: String, json: String): sttp.model.Part[sttp.client4.BasicBodyPart] =
    if json.startsWith("{") || json.startsWith("[") || json == "null" then
      sttp.client4.multipart(name, json).contentType(sttp.model.MediaType.ApplicationJson)
    else sttp.client4.multipart(name, ParamSerializer.unquoted(json))

  /** Where a download is saved: a unique path in the temporary directory. The file itself is not
    * created here, as this runs when the request is built: the backend creates it when it writes
    * a successful response, so a request that is never sent, or fails, leaves no empty file.
    */
  def temporaryDownloadFile(): java.io.File =
    java.io.File(System.getProperty("java.io.tmpdir"), s"download-${java.util.UUID.randomUUID()}.tmp")

  /** For an operation whose success responses have different types: a success status that
    * `expected` accepts is read by `as`; any other is an unexpected status, with its body,
    * since it cannot be read as the method's type. Error statuses are left to `as`.
    */
  def onlyForStatus[T](
      expected: Int => Boolean,
      as: sttp.client4.ResponseAs[Either[sttp.client4.ResponseException[String], T]]
  ): sttp.client4.ResponseAs[Either[sttp.client4.ResponseException[String], T]] =
    sttp.client4.fromMetadata(
      sttp.client4.asStringAlways.mapWithMetadata((body, meta) =>
        Left(sttp.client4.ResponseException.UnexpectedStatusCode(body, meta))),
      sttp.client4.ConditionalResponseAs(meta => !meta.isSuccess || expected(meta.code.code), as)
    )
