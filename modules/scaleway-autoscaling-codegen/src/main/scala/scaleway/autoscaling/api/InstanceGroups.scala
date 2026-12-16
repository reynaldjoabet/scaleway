/**
 * Instance Scaling Groups API
 * Instance Scaling Groups dynamically adjust their number of Instances based on defined scaling policies. Scaling actions (scale up or down) are triggered when the monitored metric exceeds the configured thresholds from your policies. Instance Scaling Groups rely on the Cockpit product to gather the Instance metrics, such as RAM or bandwidth usage. The Load Balancer of your choice, which handles traffic for the given Instance group, is automatically configured according to the scaling action so that connections are properly distributed among the set of Instances.  The purpose of this product is to maintain optimal application performance and cost efficiency by scaling your Instance group up during peak traffic and scaling it down when demand decreases. This ensures that applications have the necessary resources to handle varying loads without manual intervention, providing high availability and fault tolerance. Instance Scaling Groups are particularly useful for dynamic workloads, enabling businesses to optimize resource usage and reduce operational overhead.   <Message type=\"note\"> This product is currently in [Public Beta](https://www.scaleway.com/en/betas/). </Message>   ## Quickstart  1. Configure your environment variables.      <Message type=\"note\">     This is an optional step that seeks to simplify your usage of the Instance Scaling Groups API.     </Message>      ```bash     export SCW_SECRET_KEY=\"<API secret key>\"     export SCW_DEFAULT_ZONE=\"<Scaleway default Availability Zone>\"     export SCW_PROJECT_ID=\"<Scaleway Project ID>\"     ```  2. **Create an Instance Template**: run the following command to create an Instance template. The created template will be used by the group during scaling to start new Instances, according to the given settings.      ```bash     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       -H \"Content-Type: application/json\" \\       \"https://api.scaleway.com/autoscaling/v1alpha1/zones/$SCW_DEFAULT_ZONE/instance-templates\" \\       -d '{         \"name\": \"my_template\",         \"commercial_type\": \"PLAY2-NANO\",         \"volumes\": {             \"0\": {                 \"name\": \"boot volume\",                 \"from_snapshot\": {                     \"snapshot_id\": \"<SNAPSHOT_ID>\"                 },                 \"volume_type\": \"sbs\",                 \"boot\": true             }         },         \"private_network_ids\": [             \"<PRIVATE_NETWORK_ID>\"         ],         \"project_id\": \"'\"$SCW_PROJECT_ID\"'\"       }'     ```  3. **Create an Instance Group**: run the following command to create an Instance group. You must have already configured a Load Balancer, so that the Instance group can update its backend servers list during scaling actions. You can specify the Private Network to be used for traffic between your Load Balancer and the Instances. If specified, the given Private Network must be already attached to the Load Balancer.      ```bash     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       -H \"Content-Type: application/json\" \\       \"https://api.scaleway.com/autoscaling/v1alpha1/zones/$SCW_DEFAULT_ZONE/instance-groups\" \\       -d '{         \"project_id\": \"'\"$SCW_PROJECT_ID\"'\",         \"name\": \"my_instance_group\",         \"template_id\": \"<AUTOSCALING_TEMPLATE_ID>\",         \"capacity\": {           \"max_replicas\": 5,           \"min_replicas\": 1,           \"cooldown_delay\": \"300s\"         },         \"loadbalancer\":{             \"id\": \"<LOAD_BALANCER_ID>\",             \"backend_ids\": [\"<BACKEND_ID>\"],             \"private_network_id\": \"<PRIVATE_NETWORK_ID>\"         }       }'     ```  3. **Create Scaling Policies**: run the following command to create scaling policies. Scaling policies are a set of rules which define criteria for scaling actions. Create at least 2 policies for both scaling up and down actions.      ```bash     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       -H \"Content-Type: application/json\" \\       \"https://api.scaleway.com/autoscaling/v1alpha1/zones/$SCW_DEFAULT_ZONE/instance-policies\" \\       -d '{         \"name\": \"my-policy-scale-up\",         \"metric\": {           \"name\": \"cpu scale up\",           \"managed_metric\": \"managed_metric_instance_cpu\",           \"operator\": \"operator_greater_than\",           \"aggregate\": \"aggregate_average\",           \"sampling_range_min\": 5,           \"threshold\": 70         },         \"action\": \"scale_up\",         \"type\": \"flat_count\",         \"value\": 1,         \"priority\": 1,         \"instance_group_id\": \"<AUTOSCALING_INSTANCE_GROUP_ID>\"       }'      curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       -H \"Content-Type: application/json\" \\       \"https://api.scaleway.com/autoscaling/v1alpha1/zones/$SCW_DEFAULT_ZONE/instance-policies\" \\       -d '{         \"name\": \"my-policy-scale-down\",         \"metric\": {           \"name\": \"cpu scale down\",           \"managed_metric\": \"managed_metric_instance_cpu\",           \"operator\": \"operator_less_than\",           \"aggregate\": \"aggregate_average\",           \"sampling_range_min\": 5,           \"threshold\": 40         },         \"action\": \"scale_down\",         \"type\": \"flat_count\",         \"value\": 1,         \"priority\": 2,         \"instance_group_id\": \"<AUTOSCALING_INSTANCE_GROUP_ID>\"       }'     ```  3. **Get a list of scaling events**: run the following command to get a list of all the scaling events which occurred for the given Instance group:      ```bash     curl -X GET \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"https://api.scaleway.com/autoscaling/v1alpha1/zones/$SCW_DEFAULT_ZONE/instance-groups/<INSTANCE_GROUP_ID>/events\"     ```  4. **Delete your Instance Group**: run the following command to delete an Instance group. Ensure that you replace `<INSTANCE_GROUP_ID>` in the URL with the ID of the Instance group you want to delete.      ```bash     curl -X DELETE \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"https://api.scaleway.com/autoscaling/v1alpha1/zones/$SCW_DEFAULT_ZONE/instance-groups/<INSTANCE_GROUP_ID>\"     ```   <Message type=\"requirement\"> - You have a [Scaleway account](https://console.scaleway.com/) - You have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page - You have [installed `curl`](https://curl.se/download.html) </Message>   ## Technical information  Instance Scaling Groups rely on the [Cockpit](https://www.scaleway.com/en/docs/cockpit/) product to gather metrics and take scaling actions based on defined policies. Scaling can thus occur every 5 minutes, which is the time to re-fetch metrics from Cockpit after a previous iteration.  ### Availability Zones  The Scaleway Instance Scaling Groups API is a **zoned** API, meaning that each call must specify in its path parameters the Availability Zone for the resources concerned by the call.  The following Availability Zones are available for Instance Scaling Groups:  | Name      | API ID                           | |-----------|----------------------------------| | Paris     | `fr-par-1` `fr-par-2`            |  ## Technical limitations  - When you update an Instance template, changes are not replicated to existing Instances. If you need to refresh all existing Instances so that they comply with the new template, you must terminate them so that the group can create new Instances based on the updated template. - Custom metrics are not supported yet. You can only set scaling policies according to pre-defined \"managed metrics\". - Instance Scaling Groups do not handle the creation of Load Balancers and their associated backends. Only backend server updates for the given existing backend are managed by the group. - Instance Scaling Groups rely on the Instance status to determine whether it is healthy or not, not on the Load Balancer health check mechanism.  ## Going further  For more help using Scaleway Instance Scaling Groups, check out the following resources: - Our [Slack Community](https://www.scaleway.com/en/docs/tutorials/scaleway-slack-community/) - Our [support ticketing system](https://www.scaleway.com/en/docs/account/how-to/open-a-support-ticket/).
 *
 * The version of the OpenAPI document: v1alpha1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.autoscaling.api

import scaleway.autoscaling.models.CreateInstanceGroupRequest
import scaleway.autoscaling.models.InstanceGroup
import scaleway.autoscaling.models.ListInstanceGroupEventsResponse
import scaleway.autoscaling.models.ListInstanceGroupsResponse
import scaleway.autoscaling.models.UpdateInstanceGroupRequest
import scaleway.autoscaling.JsonSupport.{*, given}
import scaleway.autoscaling.ParamEncoding
import scaleway.autoscaling.ParamSerializer
import scaleway.autoscaling.ApiKeyLocation
import scaleway.autoscaling.ParamStyle
import scaleway.autoscaling.Helpers.*
import scaleway.autoscaling.StringEnumCodec
import com.github.plokhotnyuk.jsoniter_scala.core.{JsonValueCodec, JsonWriter}
import sttp.client4.jsoniter.*
import sttp.client4.*
import sttp.model.Method

object InstanceGroups:
  def apply(baseUrl: String = "https://api.scaleway.com"): InstanceGroups[scaleway.autoscaling.Authorization.NoAuthorization.type] = InstanceGroups(baseUrl, scaleway.autoscaling.Authorization.NoAuthorization)
  def withBasicAuth(baseUrl: String, username: String, password: String): InstanceGroups[scaleway.autoscaling.Authorization.BasicAuth] =
    InstanceGroups(baseUrl, scaleway.autoscaling.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(baseUrl: String, apiKey: String): InstanceGroups[scaleway.autoscaling.Authorization.ApiKey] =
    InstanceGroups(baseUrl, scaleway.autoscaling.Authorization.ApiKey(apiKey))

  def withBearerTokenAuth(baseUrl: String, token: String): InstanceGroups[scaleway.autoscaling.Authorization.BearerToken] =
    InstanceGroups(baseUrl, scaleway.autoscaling.Authorization.BearerToken(token))

case class InstanceGroups[Auth <: scaleway.autoscaling.Authorization] private (baseUrl: String, authConfig: scaleway.autoscaling.Authorization):
  // parsed once, not for every request: parsing costs more than building the rest of most requests
  private val baseUri = sttp.model.Uri.unsafeParse(baseUrl)

  def withBasicAuth(username: String, password: String): InstanceGroups[scaleway.autoscaling.Authorization.BasicAuth] =
    copy(authConfig = scaleway.autoscaling.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(apiKey: String): InstanceGroups[scaleway.autoscaling.Authorization.ApiKey] =
    copy(authConfig = scaleway.autoscaling.Authorization.ApiKey(apiKey))

  def withNoAuth: InstanceGroups[scaleway.autoscaling.Authorization.NoAuthorization.type] =
    copy(authConfig = scaleway.autoscaling.Authorization.NoAuthorization)

  def withBearerTokenAuth(token: String): InstanceGroups[scaleway.autoscaling.Authorization.BearerToken] =
    copy(authConfig = scaleway.autoscaling.Authorization.BearerToken(token))

  /**
   * Create a new Instance group. You must specify a `template_id`, capacity and Load Balancer object.
   * 
   * Expected answers:
   *   code 200 : InstanceGroup ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param createInstanceGroupRequest 
   */
  def createInstanceGroup(zone: String, createInstanceGroupRequest: CreateInstanceGroupRequest)(using Auth <:< scaleway.autoscaling.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], InstanceGroup]] =
    val zonePathParam = ParamEncoding.path("zone", zone, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "autoscaling", "v1alpha1", "zones", zonePathParam, "instance-groups")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.autoscaling.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(jsonBody(createInstanceGroupRequest))
      .response(asJsonBody[InstanceGroup])

  /**
   * Delete an existing Instance group, specified by its `instance_group_id`. Deleting an Instance group is permanent, and cannot be undone.
   * 
   * Expected answers:
   *   code 204 :  ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param instanceGroupId ID of the Instance group to delete.
   */
  def deleteInstanceGroup(zone: String, instanceGroupId: String)(using Auth <:< scaleway.autoscaling.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Unit]] =
    val zonePathParam = ParamEncoding.path("zone", zone, ParamStyle.SIMPLE, false)
    val instanceGroupIdPathParam = ParamEncoding.path("instance_group_id", instanceGroupId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "autoscaling", "v1alpha1", "zones", zonePathParam, "instance-groups", instanceGroupIdPathParam)

    basicRequest
      .method(Method.DELETE, requestURL)
      .auth(authConfig, scaleway.autoscaling.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asString.mapWithMetadata(ResponseAs.deserializeRightWithError(_ => Right(()))))

  /**
   * Retrieve information about an existing Instance group, specified by its `instance_group_id`. Its full details, including errors, are returned in the response object.
   * 
   * Expected answers:
   *   code 200 : InstanceGroup ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param instanceGroupId ID of the requested Instance group.
   */
  def getInstanceGroup(zone: String, instanceGroupId: String)(using Auth <:< scaleway.autoscaling.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], InstanceGroup]] =
    val zonePathParam = ParamEncoding.path("zone", zone, ParamStyle.SIMPLE, false)
    val instanceGroupIdPathParam = ParamEncoding.path("instance_group_id", instanceGroupId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "autoscaling", "v1alpha1", "zones", zonePathParam, "instance-groups", instanceGroupIdPathParam)

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.autoscaling.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJsonBody[InstanceGroup])

  /**
   * List all events for a given Instance group. By default, the events are ordered by creation date in descending order, though this can be modified via the `order_by` field.
   * 
   * Expected answers:
   *   code 200 : ListInstanceGroupEventsResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param instanceGroupId List all event logs for the Instance group ID.
   * @param orderBy Sort order of Instance groups in the response.
   * @param page Page number to return, from the paginated results.
   * @param pageSize Number of Instance groups to return per page.
   */
  def listInstanceGroupEvents(zone: String, instanceGroupId: String, orderBy: Option[ListInstanceGroupEventsEnums.OrderBy] = scala.None, page: Option[Int] = scala.None, pageSize: Option[Int] = scala.None)(using Auth <:< scaleway.autoscaling.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], ListInstanceGroupEventsResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, ParamStyle.SIMPLE, false)
    val instanceGroupIdPathParam = ParamEncoding.path("instance_group_id", instanceGroupId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "autoscaling", "v1alpha1", "zones", zonePathParam, "instance-groups", instanceGroupIdPathParam, "events")
        .addQuerySegments(ParamEncoding.query("order_by", orderBy, ParamStyle.FORM, true))
        .addQuerySegments(ParamEncoding.query("page", page, ParamStyle.FORM, true))
        .addQuerySegments(ParamEncoding.query("page_size", pageSize, ParamStyle.FORM, true))

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.autoscaling.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJsonBody[ListInstanceGroupEventsResponse])

  /**
   * List all Instance groups, for a Scaleway Organization or Scaleway Project. By default, the Instance groups returned in the list are ordered by creation date in ascending order, though this can be modified via the `order_by` field.
   * 
   * Expected answers:
   *   code 200 : ListInstanceGroupsResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param orderBy Sort order of Instance groups in the response.
   * @param page Page number to return, from the paginated results.
   * @param pageSize Number of Instance groups to return per page.
   */
  def listInstanceGroups(zone: String, orderBy: Option[ListInstanceGroupsEnums.OrderBy] = scala.None, page: Option[Int] = scala.None, pageSize: Option[Int] = scala.None)(using Auth <:< scaleway.autoscaling.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], ListInstanceGroupsResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "autoscaling", "v1alpha1", "zones", zonePathParam, "instance-groups")
        .addQuerySegments(ParamEncoding.query("order_by", orderBy, ParamStyle.FORM, true))
        .addQuerySegments(ParamEncoding.query("page", page, ParamStyle.FORM, true))
        .addQuerySegments(ParamEncoding.query("page_size", pageSize, ParamStyle.FORM, true))

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.autoscaling.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJsonBody[ListInstanceGroupsResponse])

  /**
   * Update the parameters of an existing Instance group, specified by its `instance_group_id`.
   * 
   * Expected answers:
   *   code 200 : InstanceGroup ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param instanceGroupId Instance group ID to update.
   * @param updateInstanceGroupRequest 
   */
  def updateInstanceGroup(zone: String, instanceGroupId: String, updateInstanceGroupRequest: UpdateInstanceGroupRequest)(using Auth <:< scaleway.autoscaling.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], InstanceGroup]] =
    val zonePathParam = ParamEncoding.path("zone", zone, ParamStyle.SIMPLE, false)
    val instanceGroupIdPathParam = ParamEncoding.path("instance_group_id", instanceGroupId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "autoscaling", "v1alpha1", "zones", zonePathParam, "instance-groups", instanceGroupIdPathParam)

    basicRequest
      .method(Method.PATCH, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.autoscaling.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(jsonBody(updateInstanceGroupRequest))
      .response(asJsonBody[InstanceGroup])

end InstanceGroups

/** Inline enum parameters of listInstanceGroupEvents. */
object ListInstanceGroupEventsEnums:
  enum OrderBy:
    case `created_at_desc`
    case `created_at_asc`

  object OrderBy:
    given orderByCodec: JsonValueCodec[OrderBy] =
      new StringEnumCodec[OrderBy](OrderBy.values):
        def encodeValue(x: OrderBy, out: JsonWriter): Unit = out.writeNonEscapedAsciiVal(x.toString)

/** Inline enum parameters of listInstanceGroups. */
object ListInstanceGroupsEnums:
  enum OrderBy:
    case `created_at_desc`
    case `created_at_asc`

  object OrderBy:
    given orderByCodec: JsonValueCodec[OrderBy] =
      new StringEnumCodec[OrderBy](OrderBy.values):
        def encodeValue(x: OrderBy, out: JsonWriter): Unit = out.writeNonEscapedAsciiVal(x.toString)
