/**
 * Managed Database for PostgreSQL and MySQL API
 * Managed Database for PostgreSQL and MySQL provides fully-managed relational Database Instances, with MySQL or PostgreSQL as database engines. The resource allows you to focus on development rather than administration or configuration. It comes with a high-availability mode, data replication, and automatic backups.  Compared to traditional database management, which requires customers to provide their infrastructure and resources to manage their databases, Managed Database for PostgreSQL and MySQL Instance offers the user access to Database Instances without setting up the hardware or configuring the software. Scaleway handles the provisioning, manages the configuration, and provides useful features as high availability, automated backup, user management, and more.     ## Concepts  Refer to our [dedicated concepts page](https://www.scaleway.com/en/docs/managed-databases-for-postgresql-and-mysql/concepts/) to find definitions of the different terms referring to Managed Database for PostgreSQL and MySQL.     ## Quickstart  1. Configure your environment variables.     <Message type=\"note\">     This is an optional step that seeks to simplify your usage of the APIs.     </Message>      ```bash     export SCW_ACCESS_KEY=\"<API access key>\"     export SCW_SECRET_KEY=\"<API secret key>\"     export SCW_REGION=\"<Scaleway region>\"     ``` 2. Edit the POST request payload you will use to create your Database Instance. Replace the parameters in the following example:     ```json       '{       \"project_id\": \"d8e65f2b-cce9-40b7-80fc-6a2902db6826\",       \"name\": \"myDB\",       \"engine\": \"PostgreSQL-15\",       \"tags\": [\"donnerstag\"],       \"is_ha_cluster\": true,       \"node_type\": \"db-pro2-xxs\",       \"disable_backup\": false,       \"user_name\": \"my_initial_user\",       \"password\": \"thiZ_is_v0ry_s3cret\",       \"volume_type\": \"sbs_5k\",       \"volume_size\": \"30000000000\"       }'     ```      | Parameter        | Description                                                                                                                                                                                                                                                                                                                                                                          |     | :--------------- |:-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|     | `project_id`     | The ID of the Project you want to create your Database Instance in. To find your Project ID you can **[list the projects](/api/account/project-api/#path-projects-list-all-projects-of-an-organization)** or consult the **[Scaleway console](https://console.scaleway.com/project/settings)**.                                                                                                   |     | `engine`         | **REQUIRED** Version ID of the database engine. To check the list of available engines you can use the following endpoint: `https://api.scaleway.com/rdb/v1/regions/$SCW_REGION/database-engines`                                                                                                                                                                                     |     | `name`           | Name of the Database Instance                                                                                                                                                                                                                                                                                                                                                        |     | `node_type`      | **REQUIRED** The node type. To check the list of available node types you can use the following endpoint: `https://api.scaleway.com/rdb/v1/regions/$SCW_REGION/node-types`                                                                                                                                                                                                           |     | `is_ha_cluster`  | **BOOLEAN** Defines whether High Availability is enabled for the Database Instance                                                                                                                                                                                                                                                                                                   |     | `disable_backup` | **BOOLEAN** Defines whether automated backups are disabled for the Database Instance                                                                                                                                                                                                                                                                                                 |     | `tags`           | The list of tags `[\"tag1\", \"tag2\", ...]` that will be associated with the Database Instance. Tags can be appended to the query of the [List Database Instances](#path-database-instances-list-database-instances) call to show results for only the Database Instances using a specific tag. You can also combine tags to list Database Instances that possess all the appended tags. |     | `user_name`      | **REQUIRED** Identifier of the default user, which is created concurrently with the Database Instance                                                                                                                                                                                                                                                                                |     | `password`       | **REQUIRED** Password for the default user                                                                                                                                                                                                                                                                                                                                           |     | `volume_type`    | Type of volume where data is stored. You can specify either local volume (`lssd`) or block volume (`bssd`, `sbs_5k` or `sbs_15k`). The default value is `lssd`                                                                                                                                                                                                                       |     | `volume_size`    | Volume size when volume_type is `bssd`, `sbs_5k` or `sbs_15k`. The value should be expressed in bytes. For example 30GB is expressed as 30000000000                                                                                                                                                                                                                                  | 3. Create a Database Instance by running the following command. Make sure you include the payload you edited in the previous step.     ```bash     curl -X POST \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" \\       \"Content-Type: application/json\" \\       https://api.scaleway.com/rdb/v1/regions/$SCW_REGION/instances \\       -d '{         \"project_id\": \"d8e65f2b-cce9-40b7-80fc-6a2902db6826\",         \"name\": \"myDB\",         \"engine\": \"PostgreSQL-15\",         \"tags\": [\"donnerstag\"],         \"is_ha_cluster\": true,         \"node_type\": \"db-pro2-xxs\",         \"disable_backup\": false,         \"user_name\": \"my_initial_user\",         \"password\": \"thiZ_is_v0ry_s3cret\",         \"volume_type\": \"sbs_5k\",         \"volume_size\": \"30000000000\"       }'     ``` 4. List your Database Instances.     ```bash     curl -X GET \\       -H \"Content-Type: application/json\" \\       -H \"X-Auth-Token: $SCW_SECRET_KEY\" https://api.scaleway.com/rdb/v1/regions/$SCW_REGION/instances     ```      You should get a response like the following:      <Message type=\"note\">     This is a response example, the UUIDs and IP address displayed are not real.     </Message>      ```json     {           \"id\": \"f5122f66-fb50-4cef-aa02-487ef4fc1af0\",           \"name\": \"myDB\",           \"organization_id\": \"895693aa-3915-4896-8761-c2923b008be7\",           \"project_id\": \"d8e65f2b-cce9-40b7-80fc-6a2902db6826\",           \"status\": \"ready\",           \"engine\": \"PostgreSQL-15\",           \"endpoint\": {             \"ip\": \"198.51.100.0\",             \"port\": 22245,             \"name\": null           },           \"tags\": [             \"donnerstag\"           ],           \"settings\": [],           \"backup_schedule\": {             \"frequency\": 24,             \"retention\": 7,             \"disabled\": true           },           \"is_ha_cluster\": true,           \"read_replicas\": [],           \"node_type\": \"db-pro2-xxs\",           \"volume\": {             \"type\": \"sbs_5k\",             \"size\": 30000000000           }           \"created_at\": \"2019-04-19T16:24:52.591417Z\",           \"region\": \"fr-par\"     }     ``` 5. Retrieve your Database Instance IP and port from the response.     <Message type=\"note\">     In the example above, the IP and port are `198.51.100.0` and `22245`, respectively.     </Message> 6. Connect to your Database Instance with the database client of the engine you selected.     For MySQL, run the following command:     ```bash     mysql -h <ip-address> --port <port> -p -u <user_name>     ```      For PostgreSQL, run:     ```bash     psql -h <ip-address> -p <port> -U <username> -d rdb     ```      For the recurring example, the command would look like:      ```bash     psql -h 198.51.100.0 -p 22245 -U my_initial_user -d rdb     ``` 7. Enter the database password that you defined upon creation.  You are now connected to your Managed Database.   <Message type=\"requirement\"> To perform the following steps, you must first ensure that:   - you have an account and are logged into the [Scaleway console](https://console.scaleway.com/organization)   - you have created an [API key](https://www.scaleway.com/en/docs/iam/how-to/create-api-keys/) and that the API key has sufficient [IAM permissions](https://www.scaleway.com/en/docs/iam/reference-content/permission-sets/) to perform the actions described on this page.   - you have [installed `curl`](https://curl.se/download.html) </Message>   ## Technical Information  ### Regions  Scaleway's infrastructure is spread across different [regions and Availability Zones](https://www.scaleway.com/en/docs/account/reference-content/products-availability/).  Managed Database for PostgreSQL and MySQL is available in the Paris, Amsterdam and Warsaw regions, which are represented by the following path parameters:  - `fr-par` - `nl-ams` - `pl-waw`  ### PostgreSQL specifications  #### Versions  Scaleway Database for PostgreSQL supports PostgreSQL versions 11, 12, 13, 14 and 15.  #### System  Different modules are available for installation, including TimescaleDB and PostGIS. Refer to the [Managed Database for PostgreSQL and MySQL FAQ page](https://www.scaleway.com/en/docs/managed-databases-for-postgresql-and-mysql/faq/#which-postgresql-extensions-are-available) for an extensive list of PostgreSQL extensions.  #### Database Management  You can create logical databases through the Scaleway console, the Scaleway APIs or SQL.  - databases created using the Scaleway console or the API are owned by an internal system user. These are called \"managed databases\". - databases created using SQL will be owned by the creator. These are called \"unmanaged databases\".  ### MySQL specifications  #### Versions  Scaleway Database for MySQL supports MySQL 8.  #### System  - only the [InnoDB engine](https://dev.mysql.com/doc/refman/8.0/en/innodb-storage-engine.html) is supported - the [Global Transaction Identifier (GTID)](https://dev.mysql.com/doc/refman/8.0/en/replication-gtids-concepts.html) is enabled. - [`mysql_native_password`](https://dev.mysql.com/doc/refman/8.0/en/native-pluggable-authentication.html) (default) and [`caching_sha2_password`](https://dev.mysql.com/doc/refman/8.0/en/caching-sha2-pluggable-authentication.html) authentication are supported.  #### User Management  - users with an `admin` role have access to all logical databases and can create new ones. - users created via the API are authenticated using the default authentication plugin, which can be changed in the settings.  ## Technical Limitations  ### PostgreSQL  #### User Management  - users with an `admin` role have `CREATEROLE` and `CREATEDB` privileges. - users do NOT have `SUPERUSER` nor `REPLICATION` privileges. - permission management through the Scaleway console or API is only possible for the \"managed databases\".  #### Backup and restoration  Databases that have been backed up and then restored retain the user permission settings in use at the time of backup. If you delete users after backup and then restore your backup in the same database, or if you restore a backup to a different database with different or no users, the permissions configured for them continue to exist, but with no associated owner. This error will put a stop to the restoration process.  To avoid this issue, we recommend you re-create the users you deleted. In the occasion you restore the backup to a new database, you must create new users with the same names.  ## Going Further  For more information about Managed Database for PostgreSQL and MySQL, you can check out the following pages:  * [Managed Database for PostgreSQL and MySQL Documentation](https://www.scaleway.com/en/docs/managed-databases/postgresql-and-mysql/) * [Managed Database for PostgreSQL and MySQL FAQ](https://www.scaleway.com/en/docs/managed-databases-for-postgresql-and-mysql/faq/) * [Scaleway Slack Community](https://scaleway-community.slack.com/) join the #database channel * [Contact our support team](https://console.scaleway.com/support/tickets)  ### How to migrate a database  If you wish to migrate existing databases to a Managed Database for PostgreSQL or MySQL, you can refer to the [Migrating existing databases to a Database Instance](https://www.scaleway.com/en/docs/tutorials/migrate-databases-instance/) tutorial page.  ### Troubleshoooting  #### Disk full status  If your Database Instance uses local storage, your local volume might eventually approach full capacity and shift to `disk_full` mode. This mode grants you enough space to either [upgrade your node type](https://www.scaleway.com/en/docs/managed-databases-for-postgresql-and-mysql/how-to/upgrade-version/#how-to-change-the-node-type) or [clear out space in your volume](https://www.scaleway.com/en/docs/managed-databases-for-postgresql-and-mysql/troubleshooting/disk-full/).
 *
 * The version of the OpenAPI document: v1
 * 
 *
 * NOTE: This class is auto generated by OpenAPI Generator (https://openapi-generator.tech).
 * https://openapi-generator.tech
 * Do not edit the class manually.
 */
package scaleway.postgremysql

import com.github.plokhotnyuk.jsoniter_scala.core.{JsonValueCodec, WriterConfig, readFromString, writeToString}
import com.github.plokhotnyuk.jsoniter_scala.macros.JsonCodecMaker
import sttp.model.Uri.QuerySegment

/** A parameter value after encoding, before a style lays it out on the wire. */
enum ParamValue derives CanEqual:
  case Absent
  case Scalar(value: String)
  case Items(values: Seq[String])
  case Fields(fields: Seq[(String, ParamValue)])

/** Provide a given of this to control how a type is sent as a parameter. It is found
  * at every level: for the parameter itself, a field, or a collection element. Two kinds of
  * type are not looked up: the built-in scalars (String, Boolean, Byte, Short, Int, Long,
  * Float, Double, BigDecimal, UUID, URI, LocalDate, OffsetDateTime, and Array[Byte] for
  * `format: byte`, sent as base64), whose wire format the spec's type and format fix, and
  * Option, which only says whether a value is sent.
  */
trait ParamEncoder[T]:
  def encode(value: T): ParamValue

object ParamEncoder:
  def scalar[T](f: T => String): ParamEncoder[T] = v => ParamValue.Scalar(f(v))

/** The small runtime core: serializes an encoded value for one location, by its style and explode.
  * Types that do not fit the style are rejected at compile time. What only the value tells
  * throws an IllegalArgumentException, when the request is built: a NaN or infinite number, a
  * control character in a header, or a user ParamEncoder's output that does not fit the style.
  */
object ParamSerializer:
  import ParamValue.*

  /** A style the location does not allow. The generated code never passes one, and the macro
    * rejects it at compile time: this is for a call written by hand.
    */
  private def styleNotAllowed(style: ParamStyle, allowed: Seq[ParamStyle], location: String): Nothing =
    throw IllegalArgumentException(
      s"style=${style.specName} is not allowed in $location; OpenAPI allows ${allowed.map(_.specName).mkString(", ")}")

  private def requireStyle(style: ParamStyle, allowed: Seq[ParamStyle], location: String): Unit =
    if !allowed.contains(style) then styleNotAllowed(style, allowed, location)

  private val stringCodec: JsonValueCodec[String] = JsonCodecMaker.make

  /** An enum's value as it appears in JSON, without the quotes of a JSON string. */
  def enumWireValue[T: JsonValueCodec](v: T): String = v match
    // a case without parameters is a singleton whose wire value never changes: written once,
    // then read from the cache, as writing and reading back the JSON costs more than the rest
    // of the parameter. The codec is kept with it, so another codec of the type is not misled.
    case singleton: scala.runtime.EnumValue =>
      val codec  = summon[JsonValueCodec[T]]
      val cached = enumWireValues.get(singleton)
      if cached != null && (cached._1 eq codec) then cached._2
      else
        val wire = unquoted(writeToString(v))
        enumWireValues.put(singleton, (codec, wire))
        wire
    case _ => unquoted(writeToString(v))

  private val enumWireValues = java.util.concurrent.ConcurrentHashMap[AnyRef, (JsonValueCodec[?], String)]()

  /** A text as a JSON string. */
  def quoted(text: String): String = writeToString(text)(using stringCodec)

  /** The text of a JSON string, and any other JSON as it is. */
  def unquoted(json: String): String =
    if json.startsWith("\"") then readFromString(json)(using stringCodec) else json

  def json[T: JsonValueCodec](v: T): String = writeToString(v)

  private val asciiOnly = WriterConfig.withEscapeUnicode(true)

  /** JSON with every non-ASCII character escaped as `\uXXXX`, for a header value. */
  def asciiJson[T: JsonValueCodec](v: T): String = writeToString(v, asciiOnly)

  /** A number in plain notation (`10000000000`, `0.0000001`), never in scientific notation
    * (`1.0E10`, `1E-7`), which servers that read a plain decimal reject. Values without an
    * exponent keep the form they have (`1.5`, `2.0`). NaN and the infinities are not numbers
    * in JSON or in decimal notation, so they cannot be sent.
    */
  def plainNumber(d: Double): String =
    if d.isNaN || d.isInfinite then throw IllegalArgumentException(s"$d cannot be sent as a number")
    plain(d.toString)

  def plainNumber(f: Float): String =
    if f.isNaN || f.isInfinite then throw IllegalArgumentException(s"$f cannot be sent as a number")
    plain(f.toString)

  def plainNumber(b: BigDecimal): String = b.bigDecimal.toPlainString

  /** A `date-time` (RFC 3339) as ISO_OFFSET_DATE_TIME writes it: seconds always, a fraction
    * without trailing zeros, `Z` or the offset. Written directly, in under half the formatter's
    * time; a year outside 0000-9999, which needs a sign or more digits, is left to the formatter.
    */
  def dateTime(t: java.time.OffsetDateTime): String =
    val year = t.getYear
    if year < 0 || year > 9999 then java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(t)
    else
      val b = new java.lang.StringBuilder(35)
      digits(b, year, 4).append('-')
      digits(b, t.getMonthValue, 2).append('-')
      digits(b, t.getDayOfMonth, 2).append('T')
      digits(b, t.getHour, 2).append(':')
      digits(b, t.getMinute, 2).append(':')
      digits(b, t.getSecond, 2): Unit
      var fraction = t.getNano
      if fraction != 0 then
        var width = 9
        while fraction % 10 == 0 do
          fraction /= 10
          width -= 1
        digits(b.append('.'), fraction, width): Unit
      b.append(t.getOffset.getId).toString

  /** `value`, zero-padded to `width` digits. */
  private def digits(b: java.lang.StringBuilder, value: Int, width: Int): java.lang.StringBuilder =
    var divisor = 1
    var i       = 1
    while i < width do
      divisor *= 10
      i += 1
    while divisor > 0 do
      b.append(('0' + value / divisor % 10).toChar)
      divisor /= 10
    b

  private def plain(s: String): String =
    if s.indexOf('E') < 0 then s else java.math.BigDecimal(s).stripTrailingZeros.toPlainString

  def expectSingle(v: ParamValue, where: String): String = v match
    case Scalar(s) => s
    case other     => throw IllegalArgumentException(s"$where: expected a single value, got $other")

  /** Single-valued fields, absent ones dropped, names and values passed through `encode`. */
  private def flatFields(where: String, fs: Seq[(String, ParamValue)], encode: String => String = identity): Seq[(String, String)] =
    fs.collect {
      case (k, Scalar(s)) => encode(k) -> encode(s)
      case (k, other) if other != Absent =>
        throw IllegalArgumentException(s"$where.$k: expected a single value, got $other")
    }

  /** Exploded: `k=v` pairs joined by pairSep; otherwise `k,v,k,v`, as RFC 6570 lists them. */
  private def joinPairs(
      kvs: Seq[(String, String)], explode: Boolean, keyValueSep: String, pairSep: String): String =
    val b  = new java.lang.StringBuilder
    val it = kvs.iterator
    while it.hasNext do
      val (k, s) = it.next()
      b.append(k).append(if explode then keyValueSep else ",").append(s)
      if it.hasNext then b.append(if explode then pairSep else ","): Unit
    b.toString

  /** The items joined by `separator`, each passed through `encode`. */
  private def joinItems(xs: Seq[String], separator: String, encode: String => String): String =
    val b  = new java.lang.StringBuilder
    val it = xs.iterator
    while it.hasNext do
      b.append(encode(it.next()))
      if it.hasNext then b.append(separator): Unit
    b.toString

  /** One query or form entry: a single value, or items joined by a delimiter. Kept apart so
    * a query can escape a delimiter inside an item but not the one between items.
    */
  private enum EntryValue:
    case Single(value: String)
    case Delimited(items: Seq[String], delimiter: String)

  private def entries(
      name: String, v: ParamValue, style: ParamStyle, explode: Boolean): Seq[(String, EntryValue)] =
    v match
      case Absent                  => Seq.empty
      case Scalar(s)               => Seq(name -> EntryValue.Single(s))
      case Items(xs) if xs.isEmpty => Seq.empty
      case Items(xs) if explode    => xs.map(name -> EntryValue.Single(_))
      case Items(xs)               => Seq(name -> EntryValue.Delimited(xs, delimiter(style)))
      case Fields(fs) if style == ParamStyle.DEEPOBJECT =>
        deepObjectEntries(name, fs).map((k, s) => k -> EntryValue.Single(s))
      case Fields(fs) if explode   => explodedEntries(fs)
      case Fields(fs) =>
        val kvs = flatFields(name, fs)
        if kvs.isEmpty then Seq.empty
        else Seq(name -> EntryValue.Delimited(kvs.flatMap((k, s) => Seq(k, s)), delimiter(style)))

  /** style=form, explode=true: every property under its own name. An array repeats the name;
    * a nested object, which the spec leaves undefined, uses deepObject's brackets.
    */
  private def explodedEntries(fs: Seq[(String, ParamValue)]): Seq[(String, EntryValue)] =
    fs.flatMap {
      case (k, Absent)     => Seq.empty
      case (k, Scalar(s))  => Seq(k -> EntryValue.Single(s))
      case (k, Items(xs))  => xs.map(k -> EntryValue.Single(_))
      case (k, Fields(nf)) => deepObjectEntries(k, nf).map((kk, s) => kk -> EntryValue.Single(s))
    }

  /** style=deepObject: `name[a][b]=v`; array items are indexed, `name[a][0]=v`. */
  private def deepObjectEntries(prefix: String, fs: Seq[(String, ParamValue)]): Seq[(String, String)] =
    fs.flatMap {
      case (k, Absent)     => Seq.empty
      case (k, Scalar(s))  => Seq(s"$prefix[$k]" -> s)
      case (k, Fields(nf)) => deepObjectEntries(s"$prefix[$k]", nf)
      case (k, Items(xs))  => xs.zipWithIndex.map((x, i) => s"$prefix[$k][$i]" -> x)
    }

  private def delimiter(style: ParamStyle): String = style match
    case ParamStyle.SPACEDELIMITED => " "
    case ParamStyle.PIPEDELIMITED  => "|"
    case _                         => ","

  /** RFC 6570 expansion, which OAS uses for every style, with allowReserved=false (the
    * default): every character but RFC 3986's unreserved ones is percent-encoded, a space as
    * `%20`. So a literal `,` `.` `;` `=` `|` can only be a style's own delimiter, never part of
    * a value.
    */
  private def pctEncode(s: String): String = pctEncodeExcept(s, unreserved, keepEscapes = false)

  /** The ASCII characters a mode leaves as they are: letters, digits and those of `others`. */
  private def asciiSet(others: String): Array[Boolean] =
    val kept = new Array[Boolean](128)
    for c <- ('a' to 'z') ++ ('A' to 'Z') ++ ('0' to '9') ++ others do kept(c) = true
    kept

  private val unreserved   = asciiSet("-._~")
  private val reservedKept = asciiSet("-._~:/?#[]@!$&'()*+,;=")

  private def isHexDigit(b: Byte): Boolean =
    (b >= '0' && b <= '9') || (b >= 'a' && b <= 'f') || (b >= 'A' && b <= 'F')

  /** Percent-encodes the UTF-8 bytes of `s`, but for the ASCII characters of `kept` and, with
    * keepEscapes, `%XX` escapes that are there already. A value that needs no escape is returned
    * as it is. Otherwise one pass writes into an array large enough for every byte escaped: a
    * second pass to size it exactly costs more than the bytes it saves.
    */
  private def pctEncodeExcept(s: String, kept: Array[Boolean], keepEscapes: Boolean): String =
    var i = 0
    while i < s.length && { val c = s.charAt(i); c < 128 && kept(c) } do i += 1
    if i == s.length then s
    else
      // the characters before `i` are ASCII: one byte each, at the same index
      val bytes = s.getBytes(java.nio.charset.StandardCharsets.UTF_8)
      val out   = new Array[Byte](i + (bytes.length - i) * 3)
      System.arraycopy(bytes, 0, out, 0, i)
      var o = i
      var j = i
      while j < bytes.length do
        val b = bytes(j)
        if (b >= 0 && kept(b)) ||
            (keepEscapes && b == '%' && j + 2 < bytes.length && isHexDigit(bytes(j + 1)) && isHexDigit(bytes(j + 2)))
        then
          out(o) = b
          o += 1
        else
          val c = b & 0xff
          out(o) = '%'
          out(o + 1) = hexDigits(c >> 4)
          out(o + 2) = hexDigits(c & 0xf)
          o += 3
        j += 1
      // every byte written is ASCII, so ISO-8859-1 decodes it as a plain copy
      new String(out, 0, o, java.nio.charset.StandardCharsets.ISO_8859_1)

  private val hexDigits: Array[Byte] = "0123456789ABCDEF".getBytes(java.nio.charset.StandardCharsets.US_ASCII)

  /** allowReserved=true: RFC 6570 reserved expansion. RFC 3986's reserved characters and existing
    * `%XX` escapes pass through unchanged; everything else is encoded as by pctEncode. Only the
    * caller knows which reserved characters are data: OpenAPI leaves it to them to escape those
    * that a query does not allow (`#` `[` `]`) or gives a meaning (`&` `=` `+`), e.g. as `%23`.
    */
  private def pctEncodeAllowingReserved(s: String): String = pctEncodeExcept(s, reservedKept, keepEscapes = true)

  // the encoders as function values, made once rather than on every call that passes one
  private val unreservedEncoder: String => String = pctEncode
  private val reservedEncoder: String => String   = pctEncodeAllowingReserved
  private val pathEncoder: String => String       = pctEncodePath

  /** Query parameters. */
  def query(
      name: String, v: ParamValue, style: ParamStyle, explode: Boolean, allowReserved: Boolean = false
  ): Seq[QuerySegment] =
    requireStyle(style, ParamStyle.inQuery, "a query")
    v match
      // the common cases, kept in this small method so the JIT inlines it into the caller
      case Absent                           => Nil
      case Scalar(s)                        => keyValue(pctEncode(name), encodeValue(s, allowReserved)) :: Nil
      case Items(xs) if explode && xs.nonEmpty =>
        val encodedName = pctEncode(name)
        xs.map(x => keyValue(encodedName, encodeValue(x, allowReserved)))
      case _                                => structuredQuery(name, v, style, explode, allowReserved)

  /** Delimited arrays and objects, written straight to segments: names and brackets are encoded
    * part by part, which gives the same text as encoding the whole key, as percent-encoding works
    * byte by byte.
    */
  private def structuredQuery(
      name: String, v: ParamValue, style: ParamStyle, explode: Boolean, allowReserved: Boolean): Seq[QuerySegment] =
    val encode = if allowReserved then reservedEncoder else unreservedEncoder
    v match
      case Items(xs) if xs.isEmpty => Nil
      case Items(xs)               => keyValue(pctEncode(name), joinItems(xs, encodedDelimiter(style), encode)) :: Nil
      case Fields(fs) if style == ParamStyle.DEEPOBJECT =>
        val out = List.newBuilder[QuerySegment]
        deepObjectSegments(out, pctEncode(name), fs, encode)
        out.result()
      case Fields(fs) if explode =>
        // style=form: every property under its own name; an array repeats the name, and a nested
        // object, which the spec leaves undefined, uses deepObject's brackets
        val out = List.newBuilder[QuerySegment]
        fs.foreach {
          case (_, Absent)     => ()
          case (k, Scalar(s))  => out += keyValue(pctEncode(k), encode(s))
          case (k, Items(xs))  =>
            val encodedKey = pctEncode(k)
            xs.foreach(x => out += keyValue(encodedKey, encode(x)))
          case (k, Fields(nf)) => deepObjectSegments(out, pctEncode(k), nf, encode)
        }
        out.result()
      case Fields(fs) =>
        val kvs = flatFields(name, fs, encode)
        if kvs.isEmpty then Nil
        else keyValue(pctEncode(name), joinItems(kvs.flatMap((k, s) => k :: s :: Nil), encodedDelimiter(style), identity)) :: Nil
      case _ => Nil // Absent and Scalar are handled by query

  private def encodeValue(s: String, allowReserved: Boolean): String =
    if allowReserved then pctEncodeAllowingReserved(s) else pctEncode(s)

  /** The delimiter between items, as RFC 6570 writes it: `,` as it is, the others percent-encoded. */
  private def encodedDelimiter(style: ParamStyle): String = style match
    case ParamStyle.SPACEDELIMITED => "%20"
    case ParamStyle.PIPEDELIMITED  => "%7C"
    case _                         => ","

  /** style=deepObject: `name[a][b]=v`; array items are indexed, `name[a][0]=v`. */
  private def deepObjectSegments(
      out: collection.mutable.Builder[QuerySegment, ?], encodedPrefix: String, fs: Seq[(String, ParamValue)],
      encode: String => String): Unit =
    fs.foreach {
      case (_, Absent)     => ()
      case (k, Scalar(s))  => out += keyValue(bracketed(encodedPrefix, pctEncode(k)), encode(s))
      case (k, Fields(nf)) => deepObjectSegments(out, bracketed(encodedPrefix, pctEncode(k)), nf, encode)
      case (k, Items(xs))  =>
        val key = bracketed(encodedPrefix, pctEncode(k))
        val it  = xs.iterator
        var i   = 0
        while it.hasNext do
          out += keyValue(bracketed(key, Integer.toString(i)), encode(it.next()))
          i += 1
    }

  /** `prefix[key]`, its brackets percent-encoded. */
  private def bracketed(encodedPrefix: String, encodedKey: String): String =
    new java.lang.StringBuilder(encodedPrefix.length + encodedKey.length + 6)
      .append(encodedPrefix).append("%5B").append(encodedKey).append("%5D").toString

  /** A query entry whose name and value are percent-encoded already. The name is encoded like
    * a value, so a space in it is `%20` too, not sttp's `+`.
    */
  private def keyValue(encodedName: String, encodedValue: String): QuerySegment =
    QuerySegment.KeyValue(encodedName, encodedValue, keyEncoding = identity, valueEncoding = identity)

  /** A query parameter with `content: application/json`: the value as JSON, or nothing. */
  def queryJson(name: String, json: Option[String]): Seq[QuerySegment] =
    json match
      case Some(j) => keyValue(pctEncode(name), pctEncode(j)) :: Nil
      case None    => Nil

  /** A header parameter with `content: application/json`: the JSON as is (written ASCII-only). */
  def headerJson(name: String, json: Option[String]): Map[String, String] =
    json.map(name -> _).toMap

  /** A path parameter with `content: application/json`: the JSON as one percent-encoded segment. */
  def pathJson(json: Option[String]): String =
    json.fold("")(pctEncode)

  /** A cookie parameter with `content: application/json`. The spec does not say how to encode
    * it; RFC 6265 does not allow `"` `,` `;` or spaces in a cookie value, so it is percent-encoded.
    */
  def cookieJson(name: String, json: Option[String]): Seq[(String, String)] =
    json.toSeq.map(j => name -> pctEncode(j))

  /** An application/x-www-form-urlencoded body, from the segments of each field: they are
    * encoded already, as in a query.
    */
  def urlencodedBody(fields: Seq[QuerySegment]*): String =
    val b = new java.lang.StringBuilder
    fields.foreach(_.foreach {
      case QuerySegment.KeyValue(name, value, _, _) =>
        if b.length > 0 then b.append('&'): Unit
        b.append(name).append('=').append(value)
      case _ => ()
    })
    b.toString

  /** Fields of a multipart body. */
  def multipart(name: String, v: ParamValue, style: ParamStyle, explode: Boolean): Seq[(String, String)] =
    requireStyle(style, ParamStyle.inFormField, "a form field")
    v match
      // the common cases, without the entries in between
      case Absent               => Nil
      case Scalar(s)            => (name -> s) :: Nil
      case Items(xs) if explode => xs.map(name -> _)
      case _ =>
        entries(name, v, style, explode).map {
          case (k, EntryValue.Single(s))           => k -> s
          case (k, EntryValue.Delimited(items, d)) => k -> items.mkString(d)
        }

  /** Header parameters: style=simple. Values are sent as they are, not percent-encoded, so a
    * control character (CR and LF above all, which would end the header) is rejected rather
    * than sent. Non-ASCII text is passed on: HTTP only allows it as opaque bytes (RFC 9110
    * §5.5), so use `content: application/json` for text that may contain it.
    */
  def header(name: String, v: ParamValue, explode: Boolean): Map[String, String] =
    val values = v match
      case Absent                  => Map.empty
      case Scalar(s)               => Map(name -> s)
      case Items(xs) if xs.isEmpty => Map.empty
      case Items(xs)               => Map(name -> xs.mkString(","))
      case Fields(fs) =>
        val kvs = flatFields(name, fs)
        if kvs.isEmpty then Map.empty else Map(name -> joinPairs(kvs, explode, "=", ","))
    values.foreach { (n, s) =>
      if s.exists(c => (c < ' ' && c != '\t') || c == '\u007f') then
        throw IllegalArgumentException(s"header $n: a header value cannot contain control characters such as CR or LF")
    }
    values

  /** A path value. `.` and `..` are unreserved, so RFC 6570 leaves them as they are, but as a
    * whole segment clients, proxies and servers remove them as dot segments (RFC 3986 §5.2.4)
    * and the request goes to another path. As a value they are sent as `%2E` and `%2E%2E`, the
    * same text by RFC 3986 §2.3. The `.` that label style puts before a value is left alone,
    * as the spec's own examples show it.
    */
  private def pctEncodePath(s: String): String =
    if s == "." || s == ".." then s.replace(".", "%2E") else pctEncode(s)

  /** Path parameters: style=simple, label or matrix, as an already percent-encoded segment. An
    * empty array or object is undefined in RFC 6570 (§2.3), so it expands to nothing: no `.`
    * or `;name=` prefix.
    */
  def path(rawName: String, v: ParamValue, style: ParamStyle, explode: Boolean): String =
    requireStyle(style, ParamStyle.inPath, "a path")
    // each part is encoded as it is written, with no encoded copy of the value in between
    v match
      case Absent                  => ""
      case Items(xs) if xs.isEmpty => ""
      case Scalar(raw) =>
        val s = pctEncodePath(raw)
        style match
          case ParamStyle.SIMPLE => s
          case ParamStyle.LABEL  => "." + s
          case _                 => if s.isEmpty then ";" + pctEncode(rawName) else ";" + pctEncode(rawName) + "=" + s
      case Items(xs) =>
        style match
          case ParamStyle.SIMPLE => joinItems(xs, ",", pathEncoder)
          case ParamStyle.LABEL  => "." + joinItems(xs, if explode then "." else ",", pathEncoder)
          case _ =>
            val name = pctEncode(rawName)
            if explode then ";" + name + "=" + joinItems(xs, ";" + name + "=", pathEncoder)
            else ";" + name + "=" + joinItems(xs, ",", pathEncoder)
      case Fields(fs) =>
        val kvs = flatFields(rawName, fs, pathEncoder)
        if kvs.isEmpty then ""
        else style match
          case ParamStyle.SIMPLE => joinPairs(kvs, explode, "=", ",")
          case ParamStyle.LABEL  => "." + joinPairs(kvs, explode, "=", ".")
          case _ =>
            if explode then ";" + joinPairs(kvs, explode = true, "=", ";")
            else ";" + pctEncode(rawName) + "=" + joinPairs(kvs, explode = false, "", "")

  /** Cookie parameters. Their default style, and the only one the parser reads, is `form`: values
    * are percent-encoded as RFC 6570 does (OAS 3.2.0: `greeting=Hello%2C%20world%21`). With
    * explode=true each array item or object property is its own cookie (`color=blue; color=black`),
    * otherwise they are joined with commas into one.
    */
  def cookie(name: String, v: ParamValue, explode: Boolean): Seq[(String, String)] =
    v match
      case Absent                  => Nil
      case Scalar(s)               => (name -> pctEncode(s)) :: Nil
      case Items(xs) if xs.isEmpty => Nil
      case Items(xs) if explode    => xs.map(x => name -> pctEncode(x))
      case Items(xs)               => (name -> joinItems(xs, ",", unreservedEncoder)) :: Nil
      case Fields(fs) =>
        val kvs = flatFields(name, fs, unreservedEncoder)
        if kvs.isEmpty then Nil
        else if explode then kvs
        else (name -> joinPairs(kvs, explode = false, "", "")) :: Nil