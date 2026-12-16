/**
 * Serverless SQL Databases API
 * Scaleway's Serverless SQL DB is a fully-managed and flexible service offering SQL Databases. It provides elastic scaling and a pay-per-use model, ensuring you pay only for the queries you run and storage you consume.  Designed to free you from administrative and configuration tasks, it lets you focus solely on your data and application development. We handle high availability, regular backups, and configuration.  Your database only runs when in use, hosted in our energy-efficient datacenters in Europe, reducing your carbon footprint. Data is kept securely within our regions in Paris, Amsterdam, and Warsaw. Serverless SQL DB by Scaleway is a smart choice for efficient and sustainable database management.     ## Concepts  Refer to our [dedicated concepts page](https://www.scaleway.com/en/docs/serverless/sqldb/concepts/) to find definitions of the different terms referring to Serverless SQL DB.     ## Quickstart  1. Configure your environment variables.    <Message type=\"note\">    This is an optional step that seeks to simplify your usage of the APIs.    </Message>      ```bash     export SCW_ACCESS_KEY=\"<API access key>\"     export SCW_SECRET_KEY=\"<API secret key>\"     export SCW_REGION=\"<Scaleway region>\"     ``` 2. Edit the POST request payload you will use to create your Serverless SQL DB Database. Replace the parameters in the following example:     ```json         {           \"organization_id\": \"895693aa-3915-4896-8761-c2923b008be7\",           \"project_id\": \"d8e65f2b-cce9-40b7-80fc-6a2902db6826\",           \"name\": \"myDB\",           \"cpu_min\": 0,           \"cpu_max\": 5         }     ```     | Parameter         | Description                                                                                                                                                                                                                                                                                 |    |:------------------|:--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|    | `organization_id` | Your Organization ID. It must be in UUID format. To find your Organization ID, you can consult the **[Scaleway console](https://console.scaleway.com/organization/settings)**.                                                                                                              |    | `project_id`      | The ID of the Project you want to create your Serverless SQL DB Database in. To find your Project ID you can **[list the projects](/api/account#path-projects-list-all-projects-of-an-organization)** or consult the **[Scaleway console](https://console.scaleway.com/project/settings)**. |    | `name`            | Name of the Serverless SQL DB Database                                                                                                                                                                                                                                                      |    | `cpu_min`         | The minimum number of CPUs units your Serverless SQL DB Database can scale down to.                                                                                                                                                                                                         |    | `cpu_max`         | The maximum number of CPUs units your Serverless SQL DB Database can scale up to.                                                                                                                                                                                                           | 3. Create a Database by running the following command. Make sure you include the payload you edited in the previous step.     ```bash     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"Content-Type: application/json\" \\       https://api.scaleway.com/serverless-sqldb/v1alpha1/regions/$SCW_REGION/databases \\       -d '{           \"organization_id\": \"895693aa-3915-4896-8761-c2923b008be7\",           \"project_id\": \"d8e65f2b-cce9-40b7-80fc-6a2902db6826\",           \"name\": \"myDB\",           \"cpu_min\": 0,           \"cpu_max\": 5         }'     ``` 4. List your Databases.     ```bash     curl -X GET \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" https://api.scaleway.com/serverless-sqldb/v1alpha1/regions/$SCW_REGION/databases     ```     You should get a response like the following:      <Message type=\"note\">     This is a response example, the UUIDs and IP address displayed are not real.     </Message>      ```json     {           \"id\": \"f5122f66-fb50-4cef-aa02-487ef4fc1af0\",           \"name\": \"myDB\",           \"organization_id\": \"895693aa-3915-4896-8761-c2923b008be7\",           \"project_id\": \"d8e65f2b-cce9-40b7-80fc-6a2902db6826\",           \"status\": \"ready\",           \"endpoint\": \"postgres://f5122f66-fb50-4cef-aa02-487ef4fc1af0.pg.sdb.fr-par.scw.cloud/myDB\",           \"created_at\": \"2019-04-19T16:24:52.591417Z\",           \"region\": \"fr-par\"     }     ``` 5. Retrieve your Serverless SQL DB endpoint from the response.    <Message type=\"note\">    In the example above, the Endpoint is `postgres://f5122f66-fb50-4cef-aa02-487ef4fc1af0.pg.sdb.fr-par.scw.cloud/myDB`.    </Message> 6. Connect to your Database with the psql database client using the endpoint and one of your IAM principals:      ```bash     psql postgres://<iam-principal>:<iam-api-key>@f5122f66-fb50-4cef-aa02-487ef4fc1af0.pg.sdb.fr-par.scw.cloud/myDB     ```    <Message type=\"requirement\"> To perform the following steps, you must first ensure that: - you have an account and are logged into the [Scaleway console](https://console.scaleway.com/organization) - you have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page. - you have [installed `curl`](https://curl.se/download.html)   </Message>     ## Technical Information  ### Regions  Scaleway's infrastructure is spread across different [regions and Availability Zones](https://www.scaleway.com/en/docs/account/reference-content/products-availability/).  Serverless SQL DB is available in the Paris region, which is represented by the following path parameters:  - `fr-par`  ### PostgreSQL specifications  #### Versions  Scaleway Serverless SQL DB supports PostgreSQL version 14.   ## Technical Limitations  #### User Management  - users do NOT have `SUPERUSER` nor `REPLICATION` privileges.  [//]: # (TODO: add details to User Management limitations)    ## Going Further  For more information about Serverless SQL DB , you can check out the following pages:  * [Serverless SQL DB Documentation](https://www.scaleway.com/en/docs/serverless/sqldb/) * [Scaleway Slack Community](https://scaleway-community.slack.com/) join the #database channel * [Contact our support team](https://console.scaleway.com/support/tickets).
 *
 * The version of the OpenAPI document: v1alpha1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.serverlessdatabases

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
