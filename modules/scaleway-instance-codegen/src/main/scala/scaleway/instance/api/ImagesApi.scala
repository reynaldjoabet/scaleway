/**
 * Instance API
 * Scaleway Instances are virtual machines in the cloud. Different [Instance types](https://www.scaleway.com/en/docs/instances/reference-content/choosing-instance-type/) offer different technical specifications in terms of vCPU, RAM, bandwidth and storage. Once you have created your Instance and installed your image of choice (e.g. an operating system), you can [connect to your Instance via SSH](https://www.scaleway.com/en/docs/instances/how-to/connect-to-instance/) to use it as you wish. When you are done using the Instance, you can delete it from your account.   <Message type=\"tip\"> To retrieve information about the different [images](#path-images) available to install on Scaleway Instances, check out our [Marketplace API](https://www.scaleway.com/en/developers/api/marketplace/). </Message>    ## Concepts  Refer to our [dedicated concepts page](https://www.scaleway.com/en/docs/instances/concepts/) to find definitions of all concepts and terminology related to Instances.     ## Quickstart  1. Configure your environment variables      <Message type=\"note\">     This is an optional step that seeks to simplify your usage of the Instances API. See [Availability Zones](#availability-zones) below for help choosing an Availability Zone. You can find your Project ID in the [Scaleway console](https://console.scaleway.com/project/settings).     </Message>      ```bash     export SCW_SECRET_KEY=\"<API secret key>\"     export SCW_DEFAULT_ZONE=\"<Scaleway Availability Zone>\"     export SCW_PROJECT_ID=\"<Scaleway Project ID>\"     ```  2. **Create an Instance**: Run the following command to create an Instance. You can customize the details in the payload (name, description, type, tags etc) to your needs: use the information below to adjust the payload as necessary.      ```bash     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       -H \"Content-Type: application/json\" \\       \"https://api.scaleway.com/instance/v1/zones/$SCW_DEFAULT_ZONE/servers\" \\         -d '{           \"name\": \"my-new-instance\",           \"project\": \"'\"$SCW_PROJECT_ID\"'\",           \"commercial_type\": \"GP1-S\",           \"image\": \"ubuntu_noble\",           \"enable_ipv6\": true,           \"volumes\": {             \"0\":{               \"size\": 300000000000,               \"volume_type\": \"l_ssd\"             }           }         }'     ```     | Parameter         | Description                                                                                                                                                                                                                       | Valid values                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |    |:------------------|:----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|    | `name`            | A name of your choice for the Instance (string)                                                                                                                                                                                   | Any string containing only alphanumeric characters, dots, spaces and dashes, e.g. `\"my-new-instance\"`.                                                                                                                                                                                                                                                                                                                                                                                                   |    | `project`         | The Project in which the Instance should be created (string)                                                                                                                                                                      | Any valid Scaleway Project ID (see above), e.g. `\"b4bd99e0-b389-11ed-afa1-0242ac120002\"`                                                                                                                                                                                                                                                                                                                                                                                                                 |    | `commercial-type` | The commercial Instance type to create (string)                                                                                                                                                                                   | Any valid ID of a Scaleway commercial Instance type, e.g. `\"GP1-S\"`, `\"PRO2-M\"`. Use the [List Instance Types](#path-instance-types-list-instance-types) endpoint to get a list of all valid Instance types and their IDs.                                                                                                                                                                                                                                                                               |    | `image`           | The image to install on the Instance, e.g. a particular OS (string)                                                                                                                                                               | Any Scaleway image label, e.g. `\"ubuntu_noble\"`, or any valid Scaleway image ID, e.g. `\"6fc0ade6-d6a3-4fb9-87ab-2444ac71e5c0\"` which is the ID for the `Ubuntu 24.04 Noble Numbat` image. Use the [List Instance Images](#path-images-list-instance-images) endpoint to get a list of all available images with their IDs and labels, or check out the [Scaleway Marketplace API](https://www.scaleway.com/en/developers/api/marketplace/).                                                              |    | `enable_ipv6`     | Whether to enable IPv6 on the Instance (boolean)                                                                                                                                                                                  | `true` or `false`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |    | `volumes`         | An object that specifies the storage volumes to attach to the Instance. For more information, see **Creating an Instance: the volumes object** in the [Technical information](#technical-information) section of this quickstart. | A (dictionary) object with a minimum of one key (`\"0\"`) whose value is another object containing the parameters `\"name\"` (a name for the volume), `\"size\"` (the size for the volume, in bytes), and `\"volume_type\"` (`\"l_ssd\"`). Additional keys for additional volumes should increment by 1 each time (the second volume would have a key of `1`.) Further parameters are available, and it is possible to attach existing volumes rather than creating a new one, or create a volume from a snapshot. |  3. **List your Instances**: run the following command to get a list of all the Instances in your account, with their details:      ```bash     curl -X GET \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"https://api.scaleway.com/instance/v1/zones/$SCW_DEFAULT_ZONE/servers/\"     ```  4. **Delete an Instance**: run the following command to delete an Instance, specified by its Instance ID:      ```bash     curl -X DELETE \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       -H \"Content-Type: application/json\" \\       \"https://api.scaleway.com/instance/v1/zones/$SCW_DEFAULT_ZONE/servers/<Instance-ID>\"     ```      The expected successful response is empty.   <Message type=\"requirement\"> - You have a [Scaleway account](https://console.scaleway.com/) - You have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page - You have [installed `curl`](https://curl.se/download.html) </Message>   ## Technical information  ### Availability Zones  Instances can be deployed in the following Availability Zones:  | Name      | API ID                | |-----------|-----------------------| | Paris     | `fr-par-1` `fr-par-2` `fr-par-3` | | Amsterdam | `nl-ams-1` `nl-ams-2` `nl-ams-3` | | Warsaw    | `pl-waw-1` `pl-waw-2` `pl-waw-3` |     ### Pagination  Most listing requests receive a paginated response. Requests against paginated endpoints accept two `query` arguments:  - `page`, a positive integer to choose which page to return. - `per_page`, an positive integer lower or equal to 100 to select the number of items to return per page. The default value is `50`.  Paginated endpoints usually also accept filters to search and sort results.These filters are documented along each endpoint documentation.  The `X-Total-Count` header contains the total number of items returned.     ### Creating an Instance: the volumes object  When [creating an Instance](#path-instances-create-an-instance) using the Scaleway API, the `volumes` object is **not strictly required**. However, the defaults vary depending on certain conditions:  1. If an image label is used:    - The default will be an `sbs_volume` volume.    - The size of this volume will be the OS size (typically 10GB in most cases).  2. If an image ID from the marketplace is used:    - If the Instance supports local storage:      - The default will be an `l_ssd` volume.      - The size of this volume will be the instance's maximum local storage capacity.    - Else, the volume created will depend on the marketplace's local_image type:      - SBS volume for instance_sbs type.      - l_ssd volume for instance_local type.  If you want to customize the storage configuration or add additional volumes, you will need to include the volumes object in your API request. This object should contain at least one (dictionary) object with a minimum of one key (`\"0\"`) whose value is another object containing the parameters `\"name\"` (a name for the volume), `\"size\"` (the size for the volume, in bytes), and `\"volume_type\"` (`\"sbs_volume\"` or `\"l_ssd\"`). Additional keys for additional volumes should increment by 1 each time (the second volume would have a key of `\"1\"`.)  Note that volume `size` must respect the volume constraints of the Instance's `commercial_type`: for each type of Instance, a minimum amount of storage is required, and there is also a maximum that cannot be exceeded. All Instance types support Block Storage (`sbs_volume`), some also support local storage (`l_ssd`). Read more about these constraints in the [List Instance types](#path-instance-types-list-instance-types) documentation, specifically the `volume_constraints` parameter for each type listed in the response  You can use the `volumes` object in different ways. The table below shows which parameters are required for each of the following use cases:  | Use case                | Required params       | Optional params     | Notes                                  | |-------------------------|-----------------------|---------------------|----------------------------------------| | Create a volume (`l_ssd`, `sbs_volume`) from a snapshot of an image  |  | `volume_type`, `size`, `boot` | If the `size` parameter is not set, the size of the volume will equal the size of the corresponding snapshot of the image. The image snapshot type should be compatible with the `volume_type`. | | Create a volume (`l_ssd`) from a snapshot     | `base_snapshot`, `name`, `volume_type` | `boot` |  | | Create a volume of type `sbs_volume` from a snapshot     | `base_snapshot`, `name`, `volume_type` | `size`, `boot` |  | | Create an empty volume      | `name`, `volume_type`, `size` | `boot` |  | | Attach an existing volume (`l_ssd`)  | `id` | `boot` |  | | Attach an existing volume of type `sbs_volume`   | `id`, `volume_type` | `boot` |  |   <Message type=\"note\"> This information is designed to help you correctly configure the `volumes` object when using the [Create an Instance](#path-instances-create-an-instance) or [Update an Instance](#path-instances-update-an-instance) methods. </Message>   ## Going further  For more help using Scaleway Instances, check out the following resources: - Our [main documentation](https://www.scaleway.com/en/docs/instances/) - The #instance channel on our [Slack Community](https://www.scaleway.com/en/docs/tutorials/scaleway-slack-community/) - Our [support ticketing system](https://www.scaleway.com/en/docs/account/how-to/open-a-support-ticket/).
 *
 * The version of the OpenAPI document: v1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.instance.api

import scaleway.instance.models.CreateImageRequest
import scaleway.instance.models.CreateImageResponse
import scaleway.instance.models.GetImageResponse
import scaleway.instance.models.ListImagesResponse
import scaleway.instance.models.SetImageRequest
import scaleway.instance.models.SetImageResponse
import scaleway.instance.models.UpdateImageRequest
import scaleway.instance.models.UpdateImageResponse
import scaleway.instance.JsonSupport.{*, given}
import scaleway.instance.FormStyleFormat
import scaleway.instance.ParamEncoding
import scaleway.instance.ParamSerializer
import scaleway.instance.ApiKeyLocation
import scaleway.instance.PathStyleFormat
import scaleway.instance.Helpers.*
import scaleway.instance.EnumCodec
import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec
import sttp.client4.jsoniter.*
import sttp.client4.*
import sttp.model.Method

object ImagesApi:
  def apply(baseUrl: String = "https://api.scaleway.com"): ImagesApi[scaleway.instance.Authorization.NoAuthorization.type] = ImagesApi(baseUrl, scaleway.instance.Authorization.NoAuthorization)
  def withBasicAuth(baseUrl: String, username: String, password: String): ImagesApi[scaleway.instance.Authorization.BasicAuth] =
    ImagesApi(baseUrl, scaleway.instance.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(baseUrl: String, apiKey: String): ImagesApi[scaleway.instance.Authorization.ApiKey] =
    ImagesApi(baseUrl, scaleway.instance.Authorization.ApiKey(apiKey))

  def withBearerTokenAuth(baseUrl: String, token: String): ImagesApi[scaleway.instance.Authorization.BearerToken] =
    ImagesApi(baseUrl, scaleway.instance.Authorization.BearerToken(token))

case class ImagesApi[Auth <: scaleway.instance.Authorization] private (baseUrl: String, authConfig: scaleway.instance.Authorization):
  def withBasicAuth(username: String, password: String): ImagesApi[scaleway.instance.Authorization.BasicAuth] =
    copy(authConfig = scaleway.instance.Authorization.BasicAuth(username, password))

  def withApiKeyAuth(apiKey: String): ImagesApi[scaleway.instance.Authorization.ApiKey] =
    copy(authConfig = scaleway.instance.Authorization.ApiKey(apiKey))

  def withNoAuth: ImagesApi[scaleway.instance.Authorization.NoAuthorization.type] =
    copy(authConfig = scaleway.instance.Authorization.NoAuthorization)

  def withBearerTokenAuth(token: String): ImagesApi[scaleway.instance.Authorization.BearerToken] =
    copy(authConfig = scaleway.instance.Authorization.BearerToken(token))

  /**
   * Create an Instance image from the specified snapshot ID.
   * 
   * Expected answers:
   *   code 201 : CreateImageResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param createImageRequest 
   */
  def createImage(zone: CreateImageEnums.Zone, createImageRequest: CreateImageRequest)(using Auth <:< scaleway.instance.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], CreateImageResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "instance", "v1", "zones", zonePathParam, "images")

    basicRequest
      .method(Method.POST, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.instance.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(createImageRequest))
      .response(asJson[CreateImageResponse])

  /**
   * Delete the image with the specified ID.
   * 
   * Expected answers:
   *   code 204 :  ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param imageId UUID of the image you want to delete.
   */
  def deleteImage(zone: DeleteImageEnums.Zone, imageId: String)(using Auth <:< scaleway.instance.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], Unit]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val imageIdPathParam = ParamEncoding.path("image_id", imageId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "instance", "v1", "zones", zonePathParam, "images", imageIdPathParam)

    basicRequest
      .method(Method.DELETE, requestURL)
      .auth(authConfig, scaleway.instance.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asString.mapWithMetadata(ResponseAs.deserializeRightWithError(_ => Right(()))))

  /**
   * Get details of an image with the specified ID.
   * 
   * Expected answers:
   *   code 200 : GetImageResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param imageId UUID of the image you want to get.
   */
  def getImage(zone: GetImageEnums.Zone, imageId: String)(using Auth <:< scaleway.instance.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], GetImageResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val imageIdPathParam = ParamEncoding.path("image_id", imageId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "instance", "v1", "zones", zonePathParam, "images", imageIdPathParam)

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.instance.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[GetImageResponse])

  /**
   * List all existing Instance images.
   * 
   * Expected answers:
   *   code 200 : ListImagesResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param organization 
   * @param perPage 
   * @param page 
   * @param name 
   * @param public 
   * @param arch 
   * @param project 
   * @param tags 
   */
  def listImages(zone: ListImagesEnums.Zone, organization: Option[String] = scala.None, perPage: Option[Int] = scala.None, page: Option[Int] = scala.None, name: Option[String] = scala.None, public: Option[Boolean] = scala.None, arch: Option[String] = scala.None, project: Option[String] = scala.None, tags: Option[String] = scala.None)(using Auth <:< scaleway.instance.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], ListImagesResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "instance", "v1", "zones", zonePathParam, "images")
        .addQuerySegments(ParamEncoding.query("organization", organization, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("per_page", perPage, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("page", page, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("name", name, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("public", public, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("arch", arch, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("project", project, FormStyleFormat.FORM, true))
        .addQuerySegments(ParamEncoding.query("tags", tags, FormStyleFormat.FORM, true))

    basicRequest
      .method(Method.GET, requestURL)
      .auth(authConfig, scaleway.instance.ApiKeyLocation.HEADER, "X-Auth-Token")
      .response(asJson[ListImagesResponse])

  /**
   * Replace all image properties with an image message.
   * 
   * Expected answers:
   *   code 200 : SetImageResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param id 
   * @param setImageRequest 
   */
  def setImage(zone: SetImageEnums.Zone, id: String, setImageRequest: SetImageRequest)(using Auth <:< scaleway.instance.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], SetImageResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val idPathParam = ParamEncoding.path("id", id, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "instance", "v1", "zones", zonePathParam, "images", idPathParam)

    basicRequest
      .method(Method.PUT, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.instance.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(setImageRequest))
      .response(asJson[SetImageResponse])

  /**
   * Update the properties of an image.
   * 
   * Expected answers:
   *   code 200 : UpdateImageResponse ()
   * 
   * Available security schemes:
   *   scaleway (apiKey)
   * 
   * @param zone The zone you want to target
   * @param imageId UUID of the image. (UUID format)
   * @param updateImageRequest 
   */
  def updateImage(zone: UpdateImageEnums.Zone, imageId: String, updateImageRequest: UpdateImageRequest)(using Auth <:< scaleway.instance.Authorization.ApiKey): sttp.client4.Request[Either[ResponseException[String], UpdateImageResponse]] =
    val zonePathParam = ParamEncoding.path("zone", zone, PathStyleFormat.SIMPLE, false)
    val imageIdPathParam = ParamEncoding.path("image_id", imageId, PathStyleFormat.SIMPLE, false)
    val requestURL =
      ParamEncoding.url(baseUrl, "instance", "v1", "zones", zonePathParam, "images", imageIdPathParam)

    basicRequest
      .method(Method.PATCH, requestURL)
      .contentType("application/json")
      .auth(authConfig, scaleway.instance.ApiKeyLocation.HEADER, "X-Auth-Token")
      .body(asJson(updateImageRequest))
      .response(asJson[UpdateImageResponse])

end ImagesApi

/** Inline enum parameters of createImage. */
object CreateImageEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `fr-par-3`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`
    case `it-mil-1`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "fr-par-3",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
      "it-mil-1",
    )

/** Inline enum parameters of deleteImage. */
object DeleteImageEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `fr-par-3`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`
    case `it-mil-1`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "fr-par-3",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
      "it-mil-1",
    )

/** Inline enum parameters of getImage. */
object GetImageEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `fr-par-3`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`
    case `it-mil-1`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "fr-par-3",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
      "it-mil-1",
    )

/** Inline enum parameters of listImages. */
object ListImagesEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `fr-par-3`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`
    case `it-mil-1`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "fr-par-3",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
      "it-mil-1",
    )

/** Inline enum parameters of setImage. */
object SetImageEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `fr-par-3`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`
    case `it-mil-1`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "fr-par-3",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
      "it-mil-1",
    )

/** Inline enum parameters of updateImage. */
object UpdateImageEnums:
  enum Zone:
    case `fr-par-1`
    case `fr-par-2`
    case `fr-par-3`
    case `nl-ams-1`
    case `nl-ams-2`
    case `nl-ams-3`
    case `pl-waw-1`
    case `pl-waw-2`
    case `pl-waw-3`
    case `it-mil-1`

  object Zone:
    /** Reads and writes the wire value, given in the order of the cases. */
    given zoneCodec: JsonValueCodec[Zone] = EnumCodec(
      Zone.values,
      "fr-par-1",
      "fr-par-2",
      "fr-par-3",
      "nl-ams-1",
      "nl-ams-2",
      "nl-ams-3",
      "pl-waw-1",
      "pl-waw-2",
      "pl-waw-3",
      "it-mil-1",
    )
