object Hello extends Greeting {

  @main
  def main(): Unit =
    println(greeting)

}

trait Greeting {
  lazy val greeting: String = "hello"
}
