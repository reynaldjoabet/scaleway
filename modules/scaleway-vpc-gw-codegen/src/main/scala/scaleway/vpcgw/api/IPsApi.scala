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
package scaleway.vpcgw.api

import scaleway.vpcgw.models.CreateIPRequest
import scaleway.vpcgw.models.IP
import scaleway.vpcgw.models.ListIPsResponse
import scaleway.vpcgw.models.UpdateIPRequest
import scaleway.vpcgw.JsonSupport.{*, given}
import scaleway.vpcgw.FormStyleFormat
import scaleway.vpcgw.ParamEncoding
import scaleway.vpcgw.ParamSerializer
import scaleway.vpcgw.ApiKeyLocation
import scaleway.vpcgw.PathStyleFormat
import scaleway.vpcgw.Helpers.*
import scaleway.vpcgw.EnumCodec
import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec
import sttp.client4.jsoniter.*
import sttp.client4.*
import sttp.model.Method

object IPsApi:
  def apply(baseUrl: String = "https://api.scaleway.com"): IPsApi[scaleway.vpcgw.Authorization.NoAuthorization.type] = IPsApi(baseUrl, scaleway.vpcgw.Authorization.NoAuthorization)
  def withBasicAuth(baseUrl: String, username: String, password: String): IPsApi[scaleway.vpcgw.Authorization.BasicAuth] =
    IPsApi(baseUrl, scaleway.vpcgw.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(baseUrl: String, apiKey: String): IPsApi[scaleway.vpcgw.Authorization.ApiKey] =
    IPsApi(baseUrl, scaleway.vpcgw.Authorization.ApiKey(apiKey))

  def withBearerTokenAuth(baseUrl: String, token: String): IPsApi[scaleway.vpcgw.Authorization.BearerToken] =
    IPsApi(baseUrl, scaleway.vpcgw.Authorization.BearerToken(token))

case class IPsApi[Auth <: scaleway.vpcgw.Authorization] private (baseUrl: String, authConfig: scaleway.vpcgw.Authorization):
  def withBasicAuth(username: String, password: String): IPsApi[scaleway.vpcgw.Authorization.BasicAuth] =
    copy(authConfig = scaleway.vpcgw.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(apiKey: String): IPsApi[scaleway.vpcgw.Authorization.ApiKey] =
    copy(authConfig = scaleway.vpcgw.Authorization.ApiKey(apiKey))

  def withNoAuth: IPsApi[scaleway.vpcgw.Authorization.NoAuthorization.type] =
    copy(authConfig = scaleway.vpcgw.Authorization.NoAuthorization)

  def withBearerTokenAuth(token: String): IPsApi[scaleway.vpcgw.Authorization.BearerToken] =
    copy(authConfig = scaleway.vpcgw.Authorization.BearerToken(token))

  /**
   * Create (reserve) a new flexible IP address that can be used for a Public Gateway in a specified Scaleway Project.
   * 
   * Expected answers:
   *   code 200 : IP ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param createIPRequest 
   */
  def createIP(zone: CreateIPEnums.Zone, createIPRequest: CreateIPRequest)(using Auth <:< scaleway.vpcgw.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], IP]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc-gw", "v2", "zones", zonePathParam, "ips")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.vpcgw.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(createIPRequest))
      .response(asJson[IP])

  /**
   * Delete a flexible IP address from your account. This action is irreversible.
   * 
   * Expected answers:
   *   code 204 :  ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param ipId ID of the IP address to delete. (UUID format)
   */
  def deleteIP(zone: DeleteIPEnums.Zone, ipId: String)(using Auth <:< scaleway.vpcgw.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Unit]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val ipIdPathParam = ParamEncoding.path("ip_id", ipId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc-gw", "v2", "zones", zonePathParam, "ips", ipIdPathParam)

    basicRequest
      .method(Method.DELETE, requestURL)
      .auth(authConfig, scaleway.vpcgw.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asString.mapWithMetadata(ResponseAs.deserializeRightWithError(_ => Right(()))))

  /**
   * Get details of a Public Gateway flexible IP address, identified by its IP ID. The response object contains information including which (if any) Public Gateway using this IP address, the reverse and various other metadata.
   * 
   * Expected answers:
   *   code 200 : IP ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param ipId ID of the IP address to get. (UUID format)
   */
  def getIP(zone: GetIPEnums.Zone, ipId: String)(using Auth <:< scaleway.vpcgw.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], IP]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val ipIdPathParam = ParamEncoding.path("ip_id", ipId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc-gw", "v2", "zones", zonePathParam, "ips", ipIdPathParam)

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.vpcgw.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[IP])

  /**
   * List Public Gateway flexible IP addresses. A number of filter options are available for limiting results in the response.
   * 
   * Expected answers:
   *   code 200 : ListIPsResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param orderBy Order in which to return results.
   * @param page Page number.
   * @param pageSize IP addresses per page.
   * @param organizationId Include only gateways in this Organization. (UUID format)
   * @param projectId Filter for IP addresses in this Project. (UUID format)
   * @param tags Filter for IP addresses with these tags.
   * @param reverse Filter for IP addresses that have a reverse containing this string.
   * @param isFree Filter based on whether the IP is attached to a gateway or not.
   */
  def listIPs(zone: ListIPsEnums.Zone, orderBy: Option[ListIPsEnums.OrderBy] = scala.None, page: Option[Int] = scala.None, pageSize: Option[Int] = scala.None, organizationId: Option[String] = scala.None, projectId: Option[String] = scala.None, tags: Seq[String] = Seq.empty, reverse: Option[String] = scala.None, isFree: Option[Boolean] = scala.None)(using Auth <:< scaleway.vpcgw.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], ListIPsResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc-gw", "v2", "zones", zonePathParam, "ips")
        .addQuerySegments(ParamEncoding.query("order_by", orderBy, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("page", page, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("page_size", pageSize, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("organization_id", organizationId, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("project_id", projectId, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("tags", tags, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("reverse", reverse, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("is_free", isFree, FormStyleFormat.FORM, true))

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.vpcgw.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[ListIPsResponse])

  /**
   * Update details of an existing flexible IP address, including its tags, reverse and the Public Gateway it is assigned to.
   * 
   * Expected answers:
   *   code 200 : IP ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param ipId ID of the IP address to update. (UUID format)
   * @param updateIPRequest 
   */
  def updateIP(zone: UpdateIPEnums.Zone, ipId: String, updateIPRequest: UpdateIPRequest)(using Auth <:< scaleway.vpcgw.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], IP]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val ipIdPathParam = ParamEncoding.path("ip_id", ipId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc-gw", "v2", "zones", zonePathParam, "ips", ipIdPathParam)

    basicRequest
      .method(Method.PATCH, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.vpcgw.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(updateIPRequest))
      .response(asJson[IP])

end IPsApi

/** Inline enum parameters of createIP. */
object CreateIPEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `it-mil-1`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "it-mil-1",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
    )

/** Inline enum parameters of deleteIP. */
object DeleteIPEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `it-mil-1`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "it-mil-1",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
    )

/** Inline enum parameters of getIP. */
object GetIPEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `it-mil-1`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "it-mil-1",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
    )

/** Inline enum parameters of listIPs. */
object ListIPsEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `it-mil-1`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "it-mil-1",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
    )
  enum OrderBy:
    case `created_at_asc`
    case `created_at_desc`
    case `address_asc`
    case `address_desc`
    case `reverse_asc`
    case `reverse_desc`

  object OrderBy:
    /** Reads and writes the wire value, given in the order of the cases. */
    given orderByCodec: JsonValueCodec[OrderBy] = EnumCodec(
      OrderBy.values,
      "created_at_asc",
      "created_at_desc",
      "address_asc",
      "address_desc",
      "reverse_asc",
      "reverse_desc",
    )

/** Inline enum parameters of updateIP. */
object UpdateIPEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `it-mil-1`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "it-mil-1",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
    )
