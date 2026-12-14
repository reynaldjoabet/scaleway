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
package scaleway.vpc.api

import scaleway.vpc.models.CreateVPCConnectorRequest
import scaleway.vpc.models.ListSubnetOverlapsResponse
import scaleway.vpc.models.ListVPCConnectorsResponse
import scaleway.vpc.models.UpdateVPCConnectorRequest
import scaleway.vpc.models.VPCConnector
import scaleway.vpc.JsonSupport.{*, given}
import scaleway.vpc.FormStyleFormat
import scaleway.vpc.ParamEncoding
import scaleway.vpc.ParamSerializer
import scaleway.vpc.ApiKeyLocation
import scaleway.vpc.PathStyleFormat
import scaleway.vpc.Helpers.*
import scaleway.vpc.EnumCodec
import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec
import sttp.client4.jsoniter.*
import sttp.client4.*
import sttp.model.Method

object VPCConnectorsApi:
  def apply(baseUrl: String = "https://api.scaleway.com"): VPCConnectorsApi[scaleway.vpc.Authorization.NoAuthorization.type] = VPCConnectorsApi(baseUrl, scaleway.vpc.Authorization.NoAuthorization)
  def withBasicAuth(baseUrl: String, username: String, password: String): VPCConnectorsApi[scaleway.vpc.Authorization.BasicAuth] =
    VPCConnectorsApi(baseUrl, scaleway.vpc.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(baseUrl: String, apiKey: String): VPCConnectorsApi[scaleway.vpc.Authorization.ApiKey] =
    VPCConnectorsApi(baseUrl, scaleway.vpc.Authorization.ApiKey(apiKey))

  def withBearerTokenAuth(baseUrl: String, token: String): VPCConnectorsApi[scaleway.vpc.Authorization.BearerToken] =
    VPCConnectorsApi(baseUrl, scaleway.vpc.Authorization.BearerToken(token))

case class VPCConnectorsApi[Auth <: scaleway.vpc.Authorization] private (baseUrl: String, authConfig: scaleway.vpc.Authorization):
  def withBasicAuth(username: String, password: String): VPCConnectorsApi[scaleway.vpc.Authorization.BasicAuth] =
    copy(authConfig = scaleway.vpc.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(apiKey: String): VPCConnectorsApi[scaleway.vpc.Authorization.ApiKey] =
    copy(authConfig = scaleway.vpc.Authorization.ApiKey(apiKey))

  def withNoAuth: VPCConnectorsApi[scaleway.vpc.Authorization.NoAuthorization.type] =
    copy(authConfig = scaleway.vpc.Authorization.NoAuthorization)

  def withBearerTokenAuth(token: String): VPCConnectorsApi[scaleway.vpc.Authorization.BearerToken] =
    copy(authConfig = scaleway.vpc.Authorization.BearerToken(token))

  /**
   * Create a new VPC connector in the specified region.
   * 
   * Expected answers:
   *   code 200 : VPCConnector ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param createVPCConnectorRequest 
   */
  def createVPCConnector(region: CreateVPCConnectorEnums.Region, createVPCConnectorRequest: CreateVPCConnectorRequest)(using Auth <:< scaleway.vpc.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], VPCConnector]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc", "v2", "regions", regionPathParam, "vpc-connectors")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.vpc.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(createVPCConnectorRequest))
      .response(asJson[VPCConnector])

  /**
   * Delete a VPC connector specified by its VPC connector ID.
   * 
   * Expected answers:
   *   code 204 :  ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param vpcConnectorId VPC connector ID. (UUID format)
   */
  def deleteVPCConnector(region: DeleteVPCConnectorEnums.Region, vpcConnectorId: String)(using Auth <:< scaleway.vpc.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Unit]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val vpcConnectorIdPathParam = ParamEncoding.path("vpc_connector_id", vpcConnectorId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc", "v2", "regions", regionPathParam, "vpc-connectors", vpcConnectorIdPathParam)

    basicRequest
      .method(Method.DELETE, requestURL)
      .auth(authConfig, scaleway.vpc.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asString.mapWithMetadata(ResponseAs.deserializeRightWithError(_ => Right(()))))

  /**
   * Retrieve details of an existing VPC connector, specified by its VPC connector ID.
   * 
   * Expected answers:
   *   code 200 : VPCConnector ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param vpcConnectorId VPC connector ID. (UUID format)
   */
  def getVPCConnector(region: GetVPCConnectorEnums.Region, vpcConnectorId: String)(using Auth <:< scaleway.vpc.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], VPCConnector]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val vpcConnectorIdPathParam = ParamEncoding.path("vpc_connector_id", vpcConnectorId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc", "v2", "regions", regionPathParam, "vpc-connectors", vpcConnectorIdPathParam)

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.vpc.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[VPCConnector])

  /**
   * List subnet overlaps between the VPCs on both sides of a connector, or for a specific subnet if specified.
   * 
   * Expected answers:
   *   code 200 : ListSubnetOverlapsResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param vpcConnectorId VPC Peering connector ID. (UUID format)
   * @param orderBy Sort order of the returned Subnet overlaps.
   * @param page Page number to return, from the paginated results.
   * @param pageSize Maximum number of Subnet overlaps to return per page.
   */
  def listSubnetOverlaps(region: ListSubnetOverlapsEnums.Region, vpcConnectorId: String, orderBy: Option[ListSubnetOverlapsEnums.OrderBy] = scala.None, page: Option[Int] = scala.None, pageSize: Option[Int] = scala.None)(using Auth <:< scaleway.vpc.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], ListSubnetOverlapsResponse]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val vpcConnectorIdPathParam = ParamEncoding.path("vpc_connector_id", vpcConnectorId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc", "v2", "regions", regionPathParam, "vpc-connectors", vpcConnectorIdPathParam, "subnet-overlaps")
        .addQuerySegments(ParamEncoding.query("order_by", orderBy, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("page", page, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("page_size", pageSize, FormStyleFormat.FORM, true))

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.vpc.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[ListSubnetOverlapsResponse])

  /**
   * List existing VPC connectors in the specified region.
   * 
   * Expected answers:
   *   code 200 : ListVPCConnectorsResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param orderBy Sort order of the returned VPC connectors.
   * @param page Page number to return, from the paginated results.
   * @param pageSize Maximum number of VPC connectors to return per page.
   * @param name Name to filter for. Only connectors with names containing this string will be returned.
   * @param tags Tags to filter for. Only connectors with one or more matching tags will be returned.
   * @param organizationId Organization ID to filter for. Only connectors belonging to this Organization will be returned. (UUID format)
   * @param projectId Project ID to filter for. Only connectors belonging to this Project will be returned. (UUID format)
   * @param vpcId VPC ID to filter for. Only connectors belonging to this VPC will be returned. (UUID format)
   * @param targetVpcId Target VPC ID to filter for. Only connectors belonging to this target VPC will be returned. (UUID format)
   * @param status Status of the VPC connector.
   */
  def listVPCConnectors(region: ListVPCConnectorsEnums.Region, orderBy: Option[ListVPCConnectorsEnums.OrderBy] = scala.None, page: Option[Int] = scala.None, pageSize: Option[Int] = scala.None, name: Option[String] = scala.None, tags: Seq[String] = Seq.empty, organizationId: Option[String] = scala.None, projectId: Option[String] = scala.None, vpcId: Option[String] = scala.None, targetVpcId: Option[String] = scala.None, status: Option[ListVPCConnectorsEnums.Status] = scala.None)(using Auth <:< scaleway.vpc.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], ListVPCConnectorsResponse]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc", "v2", "regions", regionPathParam, "vpc-connectors")
        .addQuerySegments(ParamEncoding.query("order_by", orderBy, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("page", page, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("page_size", pageSize, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("name", name, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("tags", tags, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("organization_id", organizationId, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("project_id", projectId, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("vpc_id", vpcId, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("target_vpc_id", targetVpcId, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("status", status, FormStyleFormat.FORM, true))

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.vpc.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[ListVPCConnectorsResponse])

  /**
   * Update parameters including name and tags of the specified VPC connector.
   * 
   * Expected answers:
   *   code 200 : VPCConnector ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param region The region you want to target
   * @param vpcConnectorId VPC connector ID. (UUID format)
   * @param updateVPCConnectorRequest 
   */
  def updateVPCConnector(region: UpdateVPCConnectorEnums.Region, vpcConnectorId: String, updateVPCConnectorRequest: UpdateVPCConnectorRequest)(using Auth <:< scaleway.vpc.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], VPCConnector]] =
    val regionPathParam = ParamEncoding.path("region", region, PathStyleFormat.SIMPLE, false)
    val vpcConnectorIdPathParam = ParamEncoding.path("vpc_connector_id", vpcConnectorId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "vpc", "v2", "regions", regionPathParam, "vpc-connectors", vpcConnectorIdPathParam)

    basicRequest
      .method(Method.PATCH, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.vpc.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(updateVPCConnectorRequest))
      .response(asJson[VPCConnector])

end VPCConnectorsApi

/** Inline enum parameters of createVPCConnector. */
object CreateVPCConnectorEnums:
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

/** Inline enum parameters of deleteVPCConnector. */
object DeleteVPCConnectorEnums:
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

/** Inline enum parameters of getVPCConnector. */
object GetVPCConnectorEnums:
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

/** Inline enum parameters of listSubnetOverlaps. */
object ListSubnetOverlapsEnums:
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
    case `subnet_asc`
    case `subnet_desc`
    case `target_subnet_asc`
    case `target_subnet_desc`

  object OrderBy:
    /** Reads and writes the wire value, given in the order of the cases. */
    given orderByCodec: JsonValueCodec[OrderBy] = EnumCodec(
      OrderBy.values,
      "subnet_asc",
      "subnet_desc",
      "target_subnet_asc",
      "target_subnet_desc",
    )

/** Inline enum parameters of listVPCConnectors. */
object ListVPCConnectorsEnums:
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
  enum Status:
    case `unknown_vpc_connector_status`
    case `orphan`
    case `peered`
    case `conflict`

  object Status:
    /** Reads and writes the wire value, given in the order of the cases. */
    given statusCodec: JsonValueCodec[Status] = EnumCodec(
      Status.values,
      "unknown_vpc_connector_status",
      "orphan",
      "peered",
      "conflict",
    )

/** Inline enum parameters of updateVPCConnector. */
object UpdateVPCConnectorEnums:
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
