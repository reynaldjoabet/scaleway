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

import scaleway.redis.models.ACLRule
import scaleway.redis.models.AddAclRulesRequest
import scaleway.redis.models.AddAclRulesResponse
import scaleway.redis.models.Cluster
import scaleway.redis.models.SetAclRulesRequest
import scaleway.redis.models.SetAclRulesResponse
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

object ACLRulesApi:
  def apply(baseUrl: String = "https://api.scaleway.com"): ACLRulesApi[scaleway.redis.Authorization.NoAuthorization.type] = ACLRulesApi(baseUrl, scaleway.redis.Authorization.NoAuthorization)
  def withBasicAuth(baseUrl: String, username: String, password: String): ACLRulesApi[scaleway.redis.Authorization.BasicAuth] =
    ACLRulesApi(baseUrl, scaleway.redis.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(baseUrl: String, apiKey: String): ACLRulesApi[scaleway.redis.Authorization.ApiKey] =
    ACLRulesApi(baseUrl, scaleway.redis.Authorization.ApiKey(apiKey))

  def withBearerTokenAuth(baseUrl: String, token: String): ACLRulesApi[scaleway.redis.Authorization.BearerToken] =
    ACLRulesApi(baseUrl, scaleway.redis.Authorization.BearerToken(token))

case class ACLRulesApi[Auth <: scaleway.redis.Authorization] private (baseUrl: String, authConfig: scaleway.redis.Authorization):
  def withBasicAuth(username: String, password: String): ACLRulesApi[scaleway.redis.Authorization.BasicAuth] =
    copy(authConfig = scaleway.redis.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(apiKey: String): ACLRulesApi[scaleway.redis.Authorization.ApiKey] =
    copy(authConfig = scaleway.redis.Authorization.ApiKey(apiKey))

  def withNoAuth: ACLRulesApi[scaleway.redis.Authorization.NoAuthorization.type] =
    copy(authConfig = scaleway.redis.Authorization.NoAuthorization)

  def withBearerTokenAuth(token: String): ACLRulesApi[scaleway.redis.Authorization.BearerToken] =
    copy(authConfig = scaleway.redis.Authorization.BearerToken(token))

  /**
   * Add an additional ACL rule to a Redis™ Database Instance (Redis™ cluster).
   * 
   * Expected answers:
   *   code 200 : AddAclRulesResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param clusterId UUID of the Database Instance you want to add ACL rules to. (UUID format)
   * @param addAclRulesRequest 
   */
  def addAclRules(zone: AddAclRulesEnums.Zone, clusterId: String, addAclRulesRequest: AddAclRulesRequest)(using Auth <:< scaleway.redis.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], AddAclRulesResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val clusterIdPathParam = ParamEncoding.path("cluster_id", clusterId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "redis", "v1", "zones", zonePathParam, "clusters", clusterIdPathParam, "acls")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.redis.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(addAclRulesRequest))
      .response(asJson[AddAclRulesResponse])

  /**
   * Delete an ACL rule of a Redis™ Database Instance (Redis™ cluster). You must specify the `acl_id` of the rule you want to delete in your request.
   * 
   * Expected answers:
   *   code 200 : Cluster ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param aclId UUID of the ACL rule you want to delete. (UUID format)
   */
  def deleteAclRule(zone: DeleteAclRuleEnums.Zone, aclId: String)(using Auth <:< scaleway.redis.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Cluster]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val aclIdPathParam = ParamEncoding.path("acl_id", aclId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "redis", "v1", "zones", zonePathParam, "acls", aclIdPathParam)

    basicRequest
      .method(Method.DELETE, requestURL)
      .auth(authConfig, scaleway.redis.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[Cluster])

  /**
   * Retrieve information about an ACL rule of a Redis™ Database Instance (Redis™ cluster). You must specify the `acl_id` of the rule in your request.
   * 
   * Expected answers:
   *   code 200 : ACLRule ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param aclId UUID of the ACL rule you want to get. (UUID format)
   */
  def getAclRule(zone: GetAclRuleEnums.Zone, aclId: String)(using Auth <:< scaleway.redis.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], ACLRule]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val aclIdPathParam = ParamEncoding.path("acl_id", aclId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "redis", "v1", "zones", zonePathParam, "acls", aclIdPathParam)

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.redis.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[ACLRule])

  /**
   * Replace all the ACL rules of a Redis™ Database Instance (Redis™ cluster).
   * 
   * Expected answers:
   *   code 200 : SetAclRulesResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param clusterId UUID of the Database Instance where the ACL rules have to be set. (UUID format)
   * @param setAclRulesRequest 
   */
  def setAclRules(zone: SetAclRulesEnums.Zone, clusterId: String, setAclRulesRequest: SetAclRulesRequest)(using Auth <:< scaleway.redis.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], SetAclRulesResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val clusterIdPathParam = ParamEncoding.path("cluster_id", clusterId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "redis", "v1", "zones", zonePathParam, "clusters", clusterIdPathParam, "acls")

    basicRequest
      .method(Method.PUT, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.redis.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(setAclRulesRequest))
      .response(asJson[SetAclRulesResponse])

end ACLRulesApi

/** Inline enum parameters of addAclRules. */
object AddAclRulesEnums:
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

/** Inline enum parameters of deleteAclRule. */
object DeleteAclRuleEnums:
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

/** Inline enum parameters of getAclRule. */
object GetAclRuleEnums:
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

/** Inline enum parameters of setAclRules. */
object SetAclRulesEnums:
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
