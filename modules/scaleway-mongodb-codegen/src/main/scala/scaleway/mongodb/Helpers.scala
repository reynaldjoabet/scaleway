/**
 * Managed MongoDB®
 * Managed MongoDB® Databases provide fully-managed document Database Instances, with MongoDB® as a database engine.  Document databases enable users to store and retrieve data in a document format, such as `json`. Compared to traditional relational databases where data is stored in a table-like format, document-type storage supports storing multiple nested keys and values in each document key.  ## Concepts  Refer to our [dedicated concepts page](https://www.scaleway.com/en/docs/managed-mongodb-databases/concepts/) to find definitions of the different terms referring to Managed MongoDB®.     ## Quickstart  1. Configure your environment variables.     <Message type=\"note\">     This is an optional step that seeks to simplify your usage of the APIs.     </Message>      ```bash     export SCW_ACCESS_KEY=\"<API access key>\"     export SCW_SECRET_KEY=\"<API secret key>\"     export SCW_REGION=\"<Scaleway region>\"     ``` 2. Edit the POST request payload you will use to create your Database Instance. Replace the parameters in the following example:     ```json       '{       \"project_id\": \"d8e65f2b-cce9-40b7-80fc-6a2902db6826\",       \"name\": \"myDB\",       \"node_amount\": 1,       \"user_name\": \"my_initial_user\",       \"password\": \"thiZ_is_v0ry_s3cret\",       \"version\": \"7.0\",       \"tags\": [\"donnerstag\"],       \"node_type\": \"mgdb-pro2-l\",       \"volume\": [         {         \"size_bytes\": 10000000000,         \"type\": \"sbs_5k\"         },       ],       \"endpoints\": [         {           \"public_network\": {}         }       ]       }'     ```     | Parameter        | Description                                                        |     | :--------------- | :----------------------------------------------------------------- |     | `project_id`     | **REQUIRED** The ID of the Project you want to create your Database Instance in. To find your Project ID you can **[list the projects](/api/account/project-api/#path-projects-list-all-projects-of-an-organization)** or consult the **[Scaleway console](https://console.scaleway.com/project/settings)**. |     | `name`           | **REQUIRED** Name of the Database Instance                                          |     | `node_amount`           | **REQUIRED** Number of nodes in the Database Instance. You can select either 1 or 3.                             |     | `user_name`      | **REQUIRED** Identifier of the default user, which is created concurrently with the Database Instance |     | `password`       | **REQUIRED** Password for the default user |     | `version`         | **REQUIRED** Version ID of the MongoDB® engine. To check the list of available version you can use the following endpoint: `https://api.scaleway.com/mongodb/v1/regions/$SCW_REGION/versions`                                           |     | `tags`           | The list of tags `[\"tag1\", \"tag2\", ...]` that will be associated with the Database Instance. Tags can be appended to the query of the [List Database Instances](#path-database-instances-list-mongodbr-database-instances) call to show results for only the Database Instances using a specific tag. You can also combine tags to list Database Instances that possess all the appended tags. |     | `node_type`      | **REQUIRED** The node type. To check the list of available node types you can use the following endpoint: `https://api.scaleway.com/mongodb/v1/regions/$SCW_REGION/node-types`                             |     | `volume.type`    | **REQUIRED** Type of volume where data is stored. You can specify either `sbs_5k` or `sbs_15k`. The default value is `sbs_5k` |     | `volume.size_bytes`    | **REQUIRED** Volume size expressed in bytes. For example 30GB is expressed as 30000000000 |     | `endpoints`    | **REQUIRED** Network connection point that allows you to access and interact with your managed Database Instance. You can leave this empty as it will be automatically generated. It takes on the following format: `{instance_id}.mgdb.{region}.scw.cloud\"`  |  3. Create a Database Instance by running the following command. Make sure you include the payload you edited in the previous step.     ```bash     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"Content-Type: application/json\" \\       https://api.scaleway.com/mongodb/v1/regions/$SCW_REGION/instances \\       -d '{       \"project_id\": \"d8e65f2b-cce9-40b7-80fc-6a2902db6826\",       \"name\": \"myDB\",       \"node_amount\": 1,       \"user_name\": \"my_initial_user\",       \"password\": \"thiZ_is_v0ry_s3cret\",       \"version\": \"7.0\",       \"tags\": [\"donnerstag\"],       \"node_type\": \"mgdb-pro2-l\",       \"volume\": [         {         \"size_bytes\": 10000000000,         \"type\": \"sbs_5k\"         }       ],       \"endpoints\":[         {           \"public_network\": {}         }       ],       }'     ``` 4. List your Database Instances.     ```bash     curl -X GET \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" https://api.scaleway.com/mongodb/v1/regions/$SCW_REGION/instances     ```      You should get a response like the following:      <Message type=\"note\">     This is a response example, the UUIDs and IP address displayed are not real.     </Message>      ```json     {       \"id\": \"ffc473a3-250a-40a1-8d12-0d8c47b2ac63\",       \"name\": \"cluster\",       \"project_id\": \"d8e65f2b-cce9-40b7-80fc-6a2902db6826\",       \"status\": \"provisioning\",       \"version\": \"7.0\",       \"tags\": [],       \"settings\": [],       \"node_amount\": 1,       \"node_type\": \"mgdb-pro2-l\",       \"volume\": {         \"type\": \"sbs_5k\",         \"size_bytes\": 10000000000       },       \"endpoints\": [         {           \"id\": \"1210e327-5f6e-4757-834d-483729dcd330\",           \"ips\": [],           \"dns_records\": [             \"ffc473a3-250a-40a1-8d12-0d8c47b2ac63.mgdb.fr-par.scw.cloud\"           ],           \"port\": 27017,           \"public_network\": {}         }       ],       \"created_at\": \"2024-10-17T12:26:46.473753Z\",       \"region\": \"fr-par\"     }      ``` 5. Retrieve your Database Instance ID from the response. 6. Get your TLS certificate in the console. 7. Connect to your Database Instance with the `mongosh` client.     ```bash     mongosh \"mongodb+srv://{database_instance_id}.mgdb.{region}.scw.cloud\" --tlsCAFile {your_certificate.pem} -u {username}     ```     <Message type=\"note\">     Alternatively, you can connect using different clients. Refer to the [How to connect to a MongoDB Database Instance](https://www.scaleway.com/en/docs/managed-mongodb-databases/how-to/connect-database-instance/) documentation page for more information.     </Message>  8. Enter the database password that you defined upon creation.  You are now connected to your Managed Database.   <Message type=\"requirement\"> To perform the following steps, you must first ensure that:   - you have an account and are logged into the [Scaleway console](https://console.scaleway.com/organization)   - you have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page.   - you have [installed `curl`](https://curl.se/download.html) </Message>   ## Technical Information  ### Regions  Scaleway's infrastructure is spread across different [regions and Availability Zones](https://www.scaleway.com/en/docs/account/reference-content/products-availability/).  Currently, Managed MongoDB® is available only in the Paris region, which is represented by the following path parameter:  - `fr-par`   ### MongoDB® specifications  #### User Management  - Currently, a single user is created when you create your Database Instance. This user has an `admin` role. - Users with an `admin` role have access to all logical databases and can create new ones.  ## Going Further  For more information about Managed MongoDB®, you can check out the following pages:  * [Managed MongoDB® Documentation](https://www.scaleway.com/en/docs/managed-mongodb-databases/) * [Scaleway Slack Community](https://scaleway-community.slack.com/) join the #database channel * [Contact our support team](https://console.scaleway.com/support/tickets).
 *
 * The version of the OpenAPI document: v1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.mongodb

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

/** The styles of query parameters and form fields, with the name the OpenAPI spec gives each. */
enum FormStyleFormat(val specName: String):
  case FORM           extends FormStyleFormat("form")
  case SPACEDELIMITED extends FormStyleFormat("spaceDelimited")
  case PIPEDELIMITED  extends FormStyleFormat("pipeDelimited")
  case DEEPOBJECT     extends FormStyleFormat("deepObject")

/** The styles of path parameters. */
enum PathStyleFormat(val specName: String):
  case SIMPLE extends PathStyleFormat("simple")
  case LABEL  extends PathStyleFormat("label")
  case MATRIX extends PathStyleFormat("matrix")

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
            ParamSerializer.query(keyParamName, ParamValue.Scalar(apiKey), FormStyleFormat.FORM, true)))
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
