pub type AdventResult {
  AdventInt(Int)
  AdventString(String)
}

pub type Day {
  Day(
    number: Int,
    part1: fn(List(String)) -> Result(AdventResult, Nil),
    part2: fn(List(String)) -> Result(AdventResult, Nil),
  )
}
