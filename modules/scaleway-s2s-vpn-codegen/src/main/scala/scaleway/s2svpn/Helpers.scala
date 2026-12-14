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
