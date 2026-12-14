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
package scaleway.s2svpn.api

import scaleway.s2svpn.models.CreateRoutingPolicyRequest
import scaleway.s2svpn.models.ListRoutingPoliciesResponse
import scaleway.s2svpn.models.RoutingPolicy
import scaleway.s2svpn.models.UpdateRoutingPolicyRequest
import scaleway.s2svpn.JsonSupport.{*, given}
import scaleway.s2svpn.FormStyleFormat
import scaleway.s2svpn.ParamEncoding
import scaleway.s2svpn.ParamSerializer
import scaleway.s2svpn.ApiKeyLocation
import scaleway.s2svpn.PathStyleFormat
import scaleway.s2svpn.Helpers.*
import scaleway.s2svpn.EnumCodec
import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec
import sttp.client4.jsoniter.*
import sttp.client4.*
import sttp.model.Method

object RoutingPoliciesApi:
  def apply(baseUrl: String = "https://api.scaleway.com"): RoutingPoliciesApi[scaleway.s2svpn.Authorization.NoAuthorization.type] = RoutingPoliciesApi(baseUrl, scaleway.s2svpn.Authorization.NoAuthorization)
  def withBasicAuth(baseUrl: String, username: String, password: String): RoutingPoliciesApi[scaleway.s2svpn.Authorization.BasicAuth] =
    RoutingPoliciesApi(baseUrl, scaleway.s2svpn.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(baseUrl: String, apiKey: String): RoutingPoliciesApi[scaleway.s2svpn.Authorization.ApiKey] =
    RoutingPoliciesApi(baseUrl, scaleway.s2svpn.Authorization.ApiKey(apiKey))

  def withBearerTokenAuth(baseUrl: String, token: String): RoutingPoliciesApi[scaleway.s2svpn.Authorization.BearerToken] =
    RoutingPoliciesApi(baseUrl, scaleway.s2svpn.Authorization.BearerToken(token))

case class RoutingPoliciesApi[Auth <: scaleway.s2svpn.Authorization] private (baseUrl: String, authConfig: scaleway.s2svpn.Authorization):
  def withBasicAuth(username: String, password: String): RoutingPoliciesApi[scaleway.s2svpn.Authorization.BasicAuth] =
    copy(authConfig = scaleway.s2svpn.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(apiKey: String): RoutingPoliciesApi[scaleway.s2svpn.Authorization.ApiKey] =
    copy(authConfig = scaleway.s2svpn.Authorization.ApiKey(apiKey))

  def withNoAuth: RoutingPoliciesApi[scaleway.s2svpn.Authorization.NoAuthorization.type] =
    copy(authConfig = scaleway.s2svpn.Authorization.NoAuthorization)

  def withBearerTokenAuth(token: String): RoutingPoliciesApi[scaleway.s2svpn.Authorization.BearerToken] =
    copy(authConfig = scaleway.s2svpn.Authorization.BearerToken(token))

  /**
   * Create a routing policy. Routing policies allow you to set IP prefix filters to define the incoming route announcements to accept from the customer gateway, and the outgoing routes to announce to the customer gateway.
   * 
   * Expected answers:
   *   code 200 : RoutingPolicy ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param createRoutingPolicyRequest 
   */
  def createRoutingPolicy(region: CreateRoutingPolicyEnums.Region, createRoutingPolicyRequest: CreateRoutingPolicyRequest)(using Auth <:< scaleway.s2svpn.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], RoutingPolicy]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "s2s-vpn", "v1alpha1", "regions", regionPathParam, "routing-policies")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.s2svpn.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(createRoutingPolicyRequest))
      .response(asJson[RoutingPolicy])

  /**
   * Delete an existing routing policy, specified by its routing policy ID.
   * 
   * Expected answers:
   *   code 204 :  ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param routingPolicyId ID of the routing policy to delete. (UUID format)
   */
  def deleteRoutingPolicy(region: DeleteRoutingPolicyEnums.Region, routingPolicyId: String)(using Auth <:< scaleway.s2svpn.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Unit]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val routingPolicyIdPathParam = ParamEncoding.path("routing_policy_id", routingPolicyId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "s2s-vpn", "v1alpha1", "regions", regionPathParam, "routing-policies", routingPolicyIdPathParam)

    basicRequest
      .method(Method.DELETE, requestURL)
      .auth(authConfig, scaleway.s2svpn.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asString.mapWithMetadata(ResponseAs.deserializeRightWithError(_ => Right(()))))

  /**
   * Get a routing policy for the given routing policy ID. The response object gives information including the policy's name, tags and prefix filters.
   * 
   * Expected answers:
   *   code 200 : RoutingPolicy ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param routingPolicyId ID of the routing policy to get. (UUID format)
   */
  def getRoutingPolicy(region: GetRoutingPolicyEnums.Region, routingPolicyId: String)(using Auth <:< scaleway.s2svpn.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], RoutingPolicy]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val routingPolicyIdPathParam = ParamEncoding.path("routing_policy_id", routingPolicyId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "s2s-vpn", "v1alpha1", "regions", regionPathParam, "routing-policies", routingPolicyIdPathParam)

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.s2svpn.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[RoutingPolicy])

  /**
   * List all routing policies in a given region. A routing policy can be attached to one or multiple connections (S2S VPN connections).
   * 
   * Expected answers:
   *   code 200 : ListRoutingPoliciesResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param page Page number to return.
   * @param pageSize Maximum number of routing policies to return per page.
   * @param orderBy Order in which to return results.
   * @param projectId Project ID to filter for. (UUID format)
   * @param organizationId Organization ID to filter for. (UUID format)
   * @param name Routing policy name to filter for.
   * @param tags Tags to filter for.
   * @param ipv6 Filter for the routing policies based on IP prefixes version.
   */
  def listRoutingPolicies(region: ListRoutingPoliciesEnums.Region, page: Option[Int] = scala.None, pageSize: Option[Int] = scala.None, orderBy: Option[ListRoutingPoliciesEnums.OrderBy] = scala.None, projectId: Option[String] = scala.None, organizationId: Option[String] = scala.None, name: Option[String] = scala.None, tags: Seq[String] = Seq.empty, ipv6: Option[Boolean] = scala.None)(using Auth <:< scaleway.s2svpn.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], ListRoutingPoliciesResponse]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "s2s-vpn", "v1alpha1", "regions", regionPathParam, "routing-policies")
        .addQuerySegments(ParamEncoding.query("page", page, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("page_size", pageSize, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("order_by", orderBy, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("project_id", projectId, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("organization_id", organizationId, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("name", name, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("tags", tags, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("ipv6", ipv6, FormStyleFormat.FORM, true))

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.s2svpn.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[ListRoutingPoliciesResponse])

  /**
   * Update an existing routing policy, specified by its routing policy ID. Its name, tags and incoming/outgoing prefix filters can be updated.
   * 
   * Expected answers:
   *   code 200 : RoutingPolicy ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param routingPolicyId ID of the routing policy to update. (UUID format)
   * @param updateRoutingPolicyRequest 
   */
  def updateRoutingPolicy(region: UpdateRoutingPolicyEnums.Region, routingPolicyId: String, updateRoutingPolicyRequest: UpdateRoutingPolicyRequest)(using Auth <:< scaleway.s2svpn.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], RoutingPolicy]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val routingPolicyIdPathParam = ParamEncoding.path("routing_policy_id", routingPolicyId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "s2s-vpn", "v1alpha1", "regions", regionPathParam, "routing-policies", routingPolicyIdPathParam)

    basicRequest
      .method(Method.PATCH, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.s2svpn.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(updateRoutingPolicyRequest))
      .response(asJson[RoutingPolicy])

end RoutingPoliciesApi

/** Inline enum parameters of createRoutingPolicy. */
object CreateRoutingPolicyEnums:
  enum Region:
    case `fr-par`
    case `it-mil`
    case `nl-ams`
    case `pl-waw`

  object Region:
    /** Reads and writes the wire value, given in the order of the cases. */
    given regionCodec: JsonValueCodec[Region] = EnumCodec(
      Region.values,
      "fr-par",
      "it-mil",
      "nl-ams",
      "pl-waw",
    )

/** Inline enum parameters of deleteRoutingPolicy. */
object DeleteRoutingPolicyEnums:
  enum Region:
    case `fr-par`
    case `it-mil`
    case `nl-ams`
    case `pl-waw`

  object Region:
    /** Reads and writes the wire value, given in the order of the cases. */
    given regionCodec: JsonValueCodec[Region] = EnumCodec(
      Region.values,
      "fr-par",
      "it-mil",
      "nl-ams",
      "pl-waw",
    )

/** Inline enum parameters of getRoutingPolicy. */
object GetRoutingPolicyEnums:
  enum Region:
    case `fr-par`
    case `it-mil`
    case `nl-ams`
    case `pl-waw`

  object Region:
    /** Reads and writes the wire value, given in the order of the cases. */
    given regionCodec: JsonValueCodec[Region] = EnumCodec(
      Region.values,
      "fr-par",
      "it-mil",
      "nl-ams",
      "pl-waw",
    )

/** Inline enum parameters of listRoutingPolicies. */
object ListRoutingPoliciesEnums:
  enum Region:
    case `fr-par`
    case `it-mil`
    case `nl-ams`
    case `pl-waw`

  object Region:
    /** Reads and writes the wire value, given in the order of the cases. */
    given regionCodec: JsonValueCodec[Region] = EnumCodec(
      Region.values,
      "fr-par",
      "it-mil",
      "nl-ams",
      "pl-waw",
    )
  enum OrderBy:
    case `created_at_asc`
    case `created_at_desc`
    case `name_asc`
    case `name_desc`

  object OrderBy:
    /** Reads and writes the wire value, given in the order of the cases. */
    given orderByCodec: JsonValueCodec[OrderBy] = EnumCodec(
      OrderBy.values,
      "created_at_asc",
      "created_at_desc",
      "name_asc",
      "name_desc",
    )

/** Inline enum parameters of updateRoutingPolicy. */
object UpdateRoutingPolicyEnums:
  enum Region:
    case `fr-par`
    case `it-mil`
    case `nl-ams`
    case `pl-waw`

  object Region:
    /** Reads and writes the wire value, given in the order of the cases. */
    given regionCodec: JsonValueCodec[Region] = EnumCodec(
      Region.values,
      "fr-par",
      "it-mil",
      "nl-ams",
      "pl-waw",
    )
