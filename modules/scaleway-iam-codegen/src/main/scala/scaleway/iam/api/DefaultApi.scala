/**
 * IAM API
 * Identity and Access Management (IAM) allows you to share access to the management of your Scaleway resources and Organization settings, in a controlled and secure manner. With IAM, you can invite other users to your Organization, as well as create IAM applications which represent non-human users with their own API keys. You define permissions for users and applications in your Organization via highly customizable policies. Policies let you specify exactly what rights users and applications (or groups of users and applications) should have within your Organization.     ## Concepts  Refer to our [dedicated IAM concepts page](https://www.scaleway.com/en/docs/iam/concepts/) to find definitions of the different terms referring to IAM.     ## Quickstart  1. Configure your environment variables.      ```bash     export ACCESS_KEY=\"<access-key>\"     export SECRET_KEY=\"<secret-key>\"     export REGION=\"<region>\"     ```  2. Create an application. Replace the parameter values in the request payload with the details of your new application.     <Message type=\"note\">     The UUIDs used in the following code examples are not real     </Message>      ```bash     curl -X POST \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" https://api.scaleway.com/iam/v1alpha1/applications \\       -d '{         \"name\": \"prod1\",         \"organization_id\": \"c6842bac-7938-4c04-9e03-f48147eee1f1\",         \"description\": \"this is my new application\"         }'     ```      | Parameter        | Description                                   |     | :--------------- | :--------------------------------------       |     | `name`           | **REQUIRED** The name of your new application |     | `organization_id`| The ID of your Scaleway Organization          |     | `description`    | The description of your application           | 3. Retrieve your application ID from the response.      ```json     {       \"id\": \"950dde46-5cba-427d-a4f5-ce5a8a79717c\",       \"name\": \"prod1\",       \"description\": \"this is my new application\",       \"created_at\": \"2023-03-08T12:34:56.123456Z\",       \"updated_at\": \"2023-03-08T12:34:56.123456Z\",       \"organization_id\": \"c6842bac-7938-4c04-9e03-f48147eee1f1\",       \"editable\": \"true\",       \"nb_api_keys\": \"0\"     }     ```  4. Create a policy. Replace the parameter values in the request payload with the details of your new application, including the application ID retrieved in the previous step.      ```bash     curl -X POST \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" https://api.scaleway.com/iam/v1alpha1/policies \\       -d '{       \"name\": \"policy-prod1\",       \"description\": \"This policy grants full access to IAM in my Organization to application prod1\",       \"organization_id\": \"c6842bac-7938-4c04-9e03-f48147eee1f1\",       \"rules\": [         {           \"permission_set_names\": [             \"IAMManager\"           ],           \"organization_id\": \"c6842bac-7938-4c04-9e03-f48147eee1f1\"         }       ],       \"application_id\": \"950dde46-5cba-427d-a4f5-ce5a8a79717c\"     }'     ```      | Parameter        | Description                                   |     | :--------------- | :--------------------------------------       |     | `name`           | **REQUIRED** The name of your new application |     | `description`| The description of your policy          |     | `organization_id`| The ID of your Scaleway Organization |     | `rules`| The [rules](https://www.scaleway.com/en/docs/iam/reference-content/policy/#rules) of your policy |     | `permission_set_names` | The permission sets you want to grant. You can either [list all permission sets](#path-permission-sets-list-permission-sets) or find a complete list in the [permission sets documentation page](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) |     | `organization_id`| The ID of the Scaleway Organization where you want your permission sets to apply. You can add one as the [scope](https://www.scaleway.com/en/docs/iam/reference-content/policy/#scope) of your policy |     | `application_id`| The ID of your application |      <Message type=\"note\">     To learn more about IAM policies, refer to our dedicated [IAM policies reference page](https://www.scaleway.com/en/docs/iam/reference-content/policy/).     </Message> 5. Create an API key for your application.      ```bash     curl -X POST \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" https://api.scaleway.com/iam/v1alpha1/api-keys \\       -d '{         \"application_id\": \"950dde46-5cba-427d-a4f5-ce5a8a79717c\",         \"expires_at\": \"2023-12-22T12:34:56.123456Z\",         \"default_project_id\": \"2aeadddc-c589-4784-8ef5-fae989a4bac8\",         \"description\": \"This is an API key for prod1\"       }'     ```      | Parameter        | Description                                                        |     | :--------------- | :----------------------------------------------------------------- |     | `application_id`     | The ID of your application |     | `expires_at`         | **OPTIONAL** The expiration date of your API key|     | `default_project_id` | **OPTIONAL** The Project ID of your preferred Project, to use with Object Storage. If no Project ID is specified, the default project is used. Refer to the [Using API Keys with Object Storage documentation page](https://www.scaleway.com/en/docs/iam/api-cli/using-api-key-object-storage/) |     | `description`        | The description of your API key | 6. Retrieve your access and secret keys from the response.     <Message type=\"note\">     The secret key is only showed once. Make sure that you copy and store both keys somewhere safe.     </Message> You can now have an IAM configuration fully set up and can begin working on your Scaleway projects.   <Message type=\"requirement\">   To perform the following steps, you must first ensure that:<br /><br />     - you have an account and are logged into the [Scaleway console](https://console.scaleway.com/organization)     - you have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page.     - you have [installed `curl`](https://curl.se/download.html) </Message>   ## Technical Limitations  * Currently, IAM users cannot be created within Scaleway Organizations, they can only be invited to join them. Refer to the [Users, groups and applications reference page](https://www.scaleway.com/en/docs/iam/reference-content/users-groups-and-applications/#users) to learn more about users.  * Access management at resource level is not yet available. You can currently scope the permission sets to a Project or to an Organization. Refer to the [Permission sets reference page](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to learn more about permission sets.  * Explicit deny permissions are not yet available. You can currently only explicitly allow access to different products or Organization management features.  ## Going Further  For more information about IAM, you can check out the following pages:  * [Identity and Access Management Documentation](https://www.scaleway.com/en/docs/iam/reference-content/overview/) * [Identity and Access Management FAQ](https://www.scaleway.com/en/docs/iam/faq/) * [Scaleway Slack Community](https://scaleway-community.slack.com/) join the #iam channel * [Contact our support team](https://console.scaleway.com/support/tickets) * [Scaleway CLI for IAM](https://github.com/scaleway/scaleway-cli/blob/master/docs/commands/iam.md) * [Scaleway Provider Terraform Documentation for IAM](https://registry.terraform.io/providers/scaleway/scaleway/latest/docs/resources/iam_api_key).
 *
 * The version of the OpenAPI document: v1alpha1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.iam.api

import scaleway.iam.models.CheckPermissionsRequest
import scaleway.iam.models.CheckPermissionsResponse
import scaleway.iam.models.GetUserConnectionsResponse
import scaleway.iam.models.InitiateUserConnectionResponse
import scaleway.iam.models.JoinUserConnectionRequest
import scaleway.iam.models.Organization
import scaleway.iam.models.RemoveUserConnectionRequest
import scaleway.iam.models.SetOrganizationAliasRequest
import scaleway.iam.models.UpdateOrganizationLoginMethodsRequest
import com.github.plokhotnyuk.jsoniter_scala.circe.JsoniterScalaCodec.*
import scaleway.iam.JsonSupport.{*, given}
import scaleway.iam.ParamEncoding
import scaleway.iam.ParamSerializer
import scaleway.iam.ApiKeyLocation
import scaleway.iam.ParamStyle
import scaleway.iam.Helpers.*
import sttp.client4.jsoniter.*
import sttp.client4.*
import sttp.model.Method

object DefaultApi:
  def apply(baseUrl: String = "https://api.scaleway.com"): DefaultApi[scaleway.iam.Authorization.NoAuthorization.type] = DefaultApi(baseUrl, scaleway.iam.Authorization.NoAuthorization)
  def withBasicAuth(baseUrl: String, username: String, password: String): DefaultApi[scaleway.iam.Authorization.BasicAuth] =
    DefaultApi(baseUrl, scaleway.iam.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(baseUrl: String, apiKey: String): DefaultApi[scaleway.iam.Authorization.ApiKey] =
    DefaultApi(baseUrl, scaleway.iam.Authorization.ApiKey(apiKey))

  def withBearerTokenAuth(baseUrl: String, token: String): DefaultApi[scaleway.iam.Authorization.BearerToken] =
    DefaultApi(baseUrl, scaleway.iam.Authorization.BearerToken(token))

case class DefaultApi[Auth <: scaleway.iam.Authorization] private (baseUrl: String, authConfig: scaleway.iam.Authorization):
  // parsed once, not for every request: parsing costs more than building the rest of most requests
  private val baseUri = sttp.model.Uri.unsafeParse(baseUrl)

  def withBasicAuth(username: String, password: String): DefaultApi[scaleway.iam.Authorization.BasicAuth] =
    copy(authConfig = scaleway.iam.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(apiKey: String): DefaultApi[scaleway.iam.Authorization.ApiKey] =
    copy(authConfig = scaleway.iam.Authorization.ApiKey(apiKey))

  def withNoAuth: DefaultApi[scaleway.iam.Authorization.NoAuthorization.type] =
    copy(authConfig = scaleway.iam.Authorization.NoAuthorization)

  def withBearerTokenAuth(token: String): DefaultApi[scaleway.iam.Authorization.BearerToken] =
    copy(authConfig = scaleway.iam.Authorization.BearerToken(token))

  /**
   * Expected answers:
   *   code 200 : CheckPermissionsResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param checkPermissionsRequest 
   */
  def checkPermissions(checkPermissionsRequest: CheckPermissionsRequest)(using Auth <:< scaleway.iam.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], CheckPermissionsResponse]] =
    val requestURL =
      ParamEncoding.url(baseUri, "iam", "v1alpha1", "check-permissions")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.iam.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(jsonBody(checkPermissionsRequest))
      .response(asJsonBody[CheckPermissionsResponse])

  /**
   * Expected answers:
   *   code 200 : Organization ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param organizationId ID of the Organization.
   */
  def getOrganization(organizationId: String)(using Auth <:< scaleway.iam.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Organization]] =
    val organizationIdPathParam = ParamEncoding.path("organization_id", organizationId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "iam", "v1alpha1", "organizations", organizationIdPathParam)

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.iam.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJsonBody[Organization])

  /**
   * Expected answers:
   *   code 200 : GetUserConnectionsResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param userId ID of the user to list connections for.
   */
  def getUserConnections(userId: String)(using Auth <:< scaleway.iam.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], GetUserConnectionsResponse]] =
    val userIdPathParam = ParamEncoding.path("user_id", userId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "iam", "v1alpha1", "users", userIdPathParam, "connections")

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.iam.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJsonBody[GetUserConnectionsResponse])

  /**
   * Expected answers:
   *   code 200 : InitiateUserConnectionResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param userId ID of the user that will be added to your connection.
   * @param body 
   */
  def initiateUserConnection(userId: String, body: io.circe.Json)(using Auth <:< scaleway.iam.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], InitiateUserConnectionResponse]] =
    val userIdPathParam = ParamEncoding.path("user_id", userId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "iam", "v1alpha1", "users", userIdPathParam, "initiate-connection")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.iam.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(jsonBody(body))
      .response(asJsonBody[InitiateUserConnectionResponse])

  /**
   * Expected answers:
   *   code 204 :  ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param userId User ID.
   * @param joinUserConnectionRequest 
   */
  def joinUserConnection(userId: String, joinUserConnectionRequest: JoinUserConnectionRequest)(using Auth <:< scaleway.iam.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Unit]] =
    val userIdPathParam = ParamEncoding.path("user_id", userId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "iam", "v1alpha1", "users", userIdPathParam, "join-connection")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.iam.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(jsonBody(joinUserConnectionRequest))
      .response(asString.mapWithMetadata(ResponseAs.deserializeRightWithError(_ => Right(()))))

  /**
   * Expected answers:
   *   code 204 :  ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param userId ID of the user you want to manage the connection for.
   * @param removeUserConnectionRequest 
   */
  def removeUserConnection(userId: String, removeUserConnectionRequest: RemoveUserConnectionRequest)(using Auth <:< scaleway.iam.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Unit]] =
    val userIdPathParam = ParamEncoding.path("user_id", userId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "iam", "v1alpha1", "users", userIdPathParam, "remove-connection")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.iam.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(jsonBody(removeUserConnectionRequest))
      .response(asString.mapWithMetadata(ResponseAs.deserializeRightWithError(_ => Right(()))))

  /**
   * This will fail if an alias has already been defined. Please contact support if you need to change your Organization's alias.
   * 
   * Expected answers:
   *   code 200 : Organization ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param organizationId ID of the Organization.
   * @param setOrganizationAliasRequest 
   */
  def setOrganizationAlias(organizationId: String, setOrganizationAliasRequest: SetOrganizationAliasRequest)(using Auth <:< scaleway.iam.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Organization]] =
    val organizationIdPathParam = ParamEncoding.path("organization_id", organizationId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "iam", "v1alpha1", "organizations", organizationIdPathParam, "alias")

    basicRequest
      .method(Method.PUT, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.iam.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(jsonBody(setOrganizationAliasRequest))
      .response(asJsonBody[Organization])

  /**
   * Expected answers:
   *   code 200 : Organization ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param organizationId ID of the Organization.
   * @param updateOrganizationLoginMethodsRequest 
   */
  def updateOrganizationLoginMethods(organizationId: String, updateOrganizationLoginMethodsRequest: UpdateOrganizationLoginMethodsRequest)(using Auth <:< scaleway.iam.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Organization]] =
    val organizationIdPathParam = ParamEncoding.path("organization_id", organizationId, ParamStyle.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUri, "iam", "v1alpha1", "organizations", organizationIdPathParam, "login-methods")

    basicRequest
      .method(Method.PATCH, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.iam.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(jsonBody(updateOrganizationLoginMethodsRequest))
      .response(asJsonBody[Organization])

end DefaultApi
