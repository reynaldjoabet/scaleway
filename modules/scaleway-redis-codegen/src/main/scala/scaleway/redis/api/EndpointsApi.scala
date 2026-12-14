/**
 * Managed Database for Redis™ API
 * Managed Database for Redis™ is a low-latency caching solution. It allows you to easily set up a secure cache and lighten the load on your main database. Based on the in-memory data storage, Managed Database for Redis™ improves your application response time and helps you provide a better experience to your users.  Using Managed Database for Redis™ as a cache optimizes the speed of your requests as copies of the most frequently used data are stored in memory, making them accessible in milliseconds.     ## Concepts  Refer to our [dedicated concepts page](https://www.scaleway.com/en/docs/managed-databases-for-redis/concepts/) to find definitions of the different terms referring to Managed Database for Redis™.     ## Quickstart  1. Configure your environment variables.     <Message type=\"note\">     This is an optional step that seeks to simplify your usage of the APIs     </Message>       ```bash     export ACCESS_KEY=\"<access-key>\"     export SECRET_KEY=\"<secret-key>\"     export SCW_ZONE=\"<zone>\"     ``` 2. Edit the POST request payload you will use to create your Redis™ Database Instance cluster. Replace the parameters in the following example:     ```json     {     \"project_id\":\"50e8d5d3-c623-4df8-a5ef-1972a5432001\",     \"name\":\"cluster1\",     \"version\":\"7.0.5\",     \"tags\":[         \"tag1\"     ],     \"node_type\":\"RED1-micro\",     \"user_name\":\"redis-user\",     \"password\":\"lxbemloZiPT1l37*\",     \"cluster_size\": 3,     \"tls_enabled\": true     }     ```      | Parameter        | Description                                                        |     | :--------------- | :----------------------------------------------------------------- |     | `project_id`     | **REQUIRED** The ID of the Project you want to create your Database Instance in. To find your Project ID you can **[list the projects](/api/account/project-api/#path-projects-list-all-projects-of-an-organization)** or consult the **[Scaleway console](https://console.scaleway.com/project/settings)**. |     | `name`           | Name of the Redis™ Database Instance                                          |     | `version`        | **REQUIRED** Version of the Redis™ engine. To check the list of available versions you can use the following endpoint: `https://api.scaleway.com/redis/v1/zones/$SCW_ZONE/cluster-versions`                                           |     | `tags`           | The list of tags `[\"tag1\", \"tag2\", ...]` that will be associated with the Redis™ Database Instance. Tags can be appended to the query of the **[List Database Instances](#path-redistm-database-instance-list-redistm-database-instances)** call to show a list of the Database Instances using a specific tag. You can also combine tags to list Database Instances that possess **all** of the appended tags. |     | `node_type`      | **REQUIRED** The node type. To check the list of available node types you can use the following endpoint: `https://api.scaleway.com/redis/v1/zones/$SCW_ZONE/node-types` |     | `user_name`      | **REQUIRED** Identifier of the default user, which is created concurrently with the Redis™ Database Instance |     | `password`       | **REQUIRED** Password for the default user |     | `cluster_size`   | **INTEGER** The number of nodes in the Redis™ Database Instance cluster. You can either set it to 1 for a standalone Database Instance, 2 for High Availability, or from 3 to 6, for cluster mode |     | `tls_enabled`    | **BOOLEAN** Whether or not to enable TLS certificates | 3. Create a Redis™ Database Instance by running the following command. Make sure you include the payload you edited in the previous step.     ```bash     curl -X POST \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" https://api.scaleway.com/redis/v1/zones/$SCW_ZONE/clusters \\       -d  '{         \"project_id\":\"50e8d5d3-c623-4df8-a5ef-1972a5432001\",         \"name\":\"cluster1\",         \"version\":\"7.0.5\",         \"tags\":[             \"tag1\"         ],         \"node_type\":\"RED1-micro\",         \"user_name\":\"redis-user\",         \"password\":\"lxbemloZiPT1l37*\",         \"cluster_size\": 2,         \"tls_enabled\": true       }'     ``` 4. List your Redis™ Database Instances.     ```bash     curl -X GET       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" https://api.scaleway.com/redis/v1/zones/$SCW_ZONE/clusters     ``` 5. Retrieve your Redis™ Database Instance IP and port from the response.     <Message type=\"note\">     In this tutorial, we will use `192.0.2.0` and `6379` as the IP and port, respectively     </Message> 6. Connect to your Database Instance with the Redis™ client.     <Message type=\"note\">     You can use only one of your node IP addresses at a time to connect to your Redis™ Database Instance, as the Redis™ CLI does not support cluster mode.     </Message>      ```bash     redis-cli -h 192.0.2.0 -p 6379 --user redis-user --askpass --tls --cacert SSL_redis-cluster1.pem     ```      <Message type=\"note\">     The command above uses TLS to add an extra layer of security to your connection. The TLS certificate is generated automatically if you set tls_enabled to true. The certificates take on the following name structure: `SSL_redis-<name-of-your-redis-database-instance>.pem`. When using connectors other than redis-cli, you might need to specify the path to your certificate.     </Message>      <Message type=\"important\">     Scaleway supports TLS1.2 and TLS1.3. If you use older versions of `libssl`, you might encounter connexion issues when using `redis-cli`. If this is the case, we recommend you check the libssl versions installed on your local machine and update if necessary.     </Message> 7. Enter the database password that you defined upon creation.  You are now connected to your Managed Database for Redis™.   <Message type=\"requirement\"> To perform the following steps, you must first ensure that:   - you have an account and are logged into the [Scaleway console](https://console.scaleway.com/organization)   - you have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page.   - you have [installed `curl`](https://curl.se/download.html) </Message>   ## Going Further  For more information about Managed Database for Redis™, you can check out the following pages:  * [Managed Database for Redis™ Documentation](https://www.scaleway.com/en/docs/managed-databases-for-redis/quickstart/) * [Managed Database for Redis™ FAQ](https://www.scaleway.com/en/docs/managed-databases-for-redis/faq/) * [Scaleway Slack Community](https://scaleway-community.slack.com/) join the #database channel * [Contact our support team](https://console.scaleway.com/support/tickets/).
 *
 * The version of the OpenAPI document: v1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.redis.api

import scaleway.redis.models.AddEndpointsRequest
import scaleway.redis.models.AddEndpointsResponse
import scaleway.redis.models.Cluster
import scaleway.redis.models.Endpoint
import scaleway.redis.models.SetEndpointsRequest
import scaleway.redis.models.SetEndpointsResponse
import scaleway.redis.models.UpdateEndpointRequest
import scaleway.redis.JsonSupport.{*, given}
import scaleway.redis.FormStyleFormat
import scaleway.redis.ParamEncoding
import scaleway.redis.ParamSerializer
import scaleway.redis.ApiKeyLocation
import scaleway.redis.PathStyleFormat
import scaleway.redis.Helpers.*
import scaleway.redis.EnumCodec
import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec
import sttp.client4.jsoniter.*
import sttp.client4.*
import sttp.model.Method

object EndpointsApi:
  def apply(baseUrl: String = "https://api.scaleway.com"): EndpointsApi[scaleway.redis.Authorization.NoAuthorization.type] = EndpointsApi(baseUrl, scaleway.redis.Authorization.NoAuthorization)
  def withBasicAuth(baseUrl: String, username: String, password: String): EndpointsApi[scaleway.redis.Authorization.BasicAuth] =
    EndpointsApi(baseUrl, scaleway.redis.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(baseUrl: String, apiKey: String): EndpointsApi[scaleway.redis.Authorization.ApiKey] =
    EndpointsApi(baseUrl, scaleway.redis.Authorization.ApiKey(apiKey))

  def withBearerTokenAuth(baseUrl: String, token: String): EndpointsApi[scaleway.redis.Authorization.BearerToken] =
    EndpointsApi(baseUrl, scaleway.redis.Authorization.BearerToken(token))

case class EndpointsApi[Auth <: scaleway.redis.Authorization] private (baseUrl: String, authConfig: scaleway.redis.Authorization):
  def withBasicAuth(username: String, password: String): EndpointsApi[scaleway.redis.Authorization.BasicAuth] =
    copy(authConfig = scaleway.redis.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(apiKey: String): EndpointsApi[scaleway.redis.Authorization.ApiKey] =
    copy(authConfig = scaleway.redis.Authorization.ApiKey(apiKey))

  def withNoAuth: EndpointsApi[scaleway.redis.Authorization.NoAuthorization.type] =
    copy(authConfig = scaleway.redis.Authorization.NoAuthorization)

  def withBearerTokenAuth(token: String): EndpointsApi[scaleway.redis.Authorization.BearerToken] =
    copy(authConfig = scaleway.redis.Authorization.BearerToken(token))

  /**
   * Add a new endpoint for a Redis™ Database Instance (Redis™ cluster). You can add `private_network` or `public_network` specifications to the body of the request.
   * 
   * Expected answers:
   *   code 200 : AddEndpointsResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param clusterId UUID of the Database Instance you want to add endpoints to. (UUID format)
   * @param addEndpointsRequest 
   */
  def addEndpoints(zone: AddEndpointsEnums.Zone, clusterId: String, addEndpointsRequest: AddEndpointsRequest)(using Auth <:< scaleway.redis.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], AddEndpointsResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val clusterIdPathParam = ParamEncoding.path("cluster_id", clusterId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "redis", "v1", "zones", zonePathParam, "clusters", clusterIdPathParam, "endpoints")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.redis.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(addEndpointsRequest))
      .response(asJson[AddEndpointsResponse])

  /**
   * Delete the endpoint of a Redis™ Database Instance (Redis™ cluster). You must specify the `region` and `endpoint_id` parameters of the endpoint you want to delete. Note that might need to update any environment configurations that point to the deleted endpoint.
   * 
   * Expected answers:
   *   code 200 : Cluster ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param endpointId UUID of the endpoint you want to delete. (UUID format)
   */
  def deleteEndpoint(zone: DeleteEndpointEnums.Zone, endpointId: String)(using Auth <:< scaleway.redis.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Cluster]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val endpointIdPathParam = ParamEncoding.path("endpoint_id", endpointId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "redis", "v1", "zones", zonePathParam, "endpoints", endpointIdPathParam)

    basicRequest
      .method(Method.DELETE, requestURL)
      .auth(authConfig, scaleway.redis.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[Cluster])

  /**
   * Retrieve information about a Redis™ Database Instance (Redis™ cluster) endpoint. Full details about the endpoint, like `ips`, `port`, `private_network` and `public_network` specifications are returned in the response.
   * 
   * Expected answers:
   *   code 200 : Endpoint ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param endpointId UUID of the endpoint you want to get. (UUID format)
   */
  def getEndpoint(zone: GetEndpointEnums.Zone, endpointId: String)(using Auth <:< scaleway.redis.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Endpoint]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val endpointIdPathParam = ParamEncoding.path("endpoint_id", endpointId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "redis", "v1", "zones", zonePathParam, "endpoints", endpointIdPathParam)

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.redis.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[Endpoint])

  /**
   * Update an endpoint for a Redis™ Database Instance (Redis™ cluster). You must specify the `cluster_id` and the `endpoints` parameters in your request.
   * 
   * Expected answers:
   *   code 200 : SetEndpointsResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param clusterId UUID of the Database Instance where the endpoints have to be set. (UUID format)
   * @param setEndpointsRequest 
   */
  def setEndpoints(zone: SetEndpointsEnums.Zone, clusterId: String, setEndpointsRequest: SetEndpointsRequest)(using Auth <:< scaleway.redis.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], SetEndpointsResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val clusterIdPathParam = ParamEncoding.path("cluster_id", clusterId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "redis", "v1", "zones", zonePathParam, "clusters", clusterIdPathParam, "endpoints")

    basicRequest
      .method(Method.PUT, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.redis.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(setEndpointsRequest))
      .response(asJson[SetEndpointsResponse])

  /**
   * Update information about a Redis™ Database Instance (Redis™ cluster) endpoint. Full details about the endpoint, like `ips`, `port`, `private_network` and `public_network` specifications are returned in the response.
   * 
   * Expected answers:
   *   code 200 : Endpoint ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param endpointId UUID of the endpoint you want to get. (UUID format)
   * @param updateEndpointRequest 
   */
  def updateEndpoint(zone: UpdateEndpointEnums.Zone, endpointId: String, updateEndpointRequest: UpdateEndpointRequest)(using Auth <:< scaleway.redis.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Endpoint]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val endpointIdPathParam = ParamEncoding.path("endpoint_id", endpointId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "redis", "v1", "zones", zonePathParam, "endpoints", endpointIdPathParam)

    basicRequest
      .method(Method.PATCH, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.redis.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(updateEndpointRequest))
      .response(asJson[Endpoint])

end EndpointsApi

/** Inline enum parameters of addEndpoints. */
object AddEndpointsEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `nl-ams-1`
    case `nl-ams-2`
    case `pl-waw-1`
    case `pl-waw-2`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "nl-ams-1",
      "nl-ams-2",
      "pl-waw-1",
      "pl-waw-2",
    )

/** Inline enum parameters of deleteEndpoint. */
object DeleteEndpointEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `nl-ams-1`
    case `nl-ams-2`
    case `pl-waw-1`
    case `pl-waw-2`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "nl-ams-1",
      "nl-ams-2",
      "pl-waw-1",
      "pl-waw-2",
    )

/** Inline enum parameters of getEndpoint. */
object GetEndpointEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `nl-ams-1`
    case `nl-ams-2`
    case `pl-waw-1`
    case `pl-waw-2`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "nl-ams-1",
      "nl-ams-2",
      "pl-waw-1",
      "pl-waw-2",
    )

/** Inline enum parameters of setEndpoints. */
object SetEndpointsEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `nl-ams-1`
    case `nl-ams-2`
    case `pl-waw-1`
    case `pl-waw-2`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "nl-ams-1",
      "nl-ams-2",
      "pl-waw-1",
      "pl-waw-2",
    )

/** Inline enum parameters of updateEndpoint. */
object UpdateEndpointEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `nl-ams-1`
    case `nl-ams-2`
    case `pl-waw-1`
    case `pl-waw-2`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "nl-ams-1",
      "nl-ams-2",
      "pl-waw-1",
      "pl-waw-2",
    )
