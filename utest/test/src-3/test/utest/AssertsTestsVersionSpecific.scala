package test.utest
import utest._

object AssertsTestsVersionSpecific extends utest.TestSuite{


  def tests = Tests{
    test("inlinedEqualityWithoutSourceCode"){
      // `.nn` is an inline method from the Scala 3 standard library whose body
      // contains an `==`. Once inlined, that `==` has no source code available,
      // which used to crash the `assert` macro with `None.get`
      // https://github.com/com-lihaoyi/utest/issues/417
      val s: String | Null = "hello"
      assert(s.nn.length == 5)
      assert(s.nn == "hello")

      val e = assertThrows[utest.AssertionError] {
        assert(s.nn == "world")
      }
      assert(e.getMessage.contains("s.nn"))
    }
    test("assertCompileError"){
      test("failure"){
        test - {
          try assertCompileError("1 + 1").check("")
          catch { case e: utest.AssertionError =>
            assert(e.getMessage ==
              """assertCompileError check failed to have a compilation error when compiling
                |1 + 1""".stripMargin)
          }
        }

        test - {
          try {
            val x = 0
            assertCompileError("x + x").check("")
          }
          catch { case e: utest.AssertionError =>
            assert(e.getMessage ==
              """assertCompileError check failed to have a compilation error when compiling
                |x + x""".stripMargin)
          }
        }

        test - assertCompileError(
            """assertCompileError("1" * 2).check("")"""
          ).check("""assertCompileError("1" * 2).check("")
                      |                   ^""".stripMargin,
              """argument to compileError must be a statically known String but was: augmentString("1").*(2)"""
          )
      }
    }
  }
}
