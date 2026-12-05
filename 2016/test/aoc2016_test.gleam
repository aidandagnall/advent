import day
import days/day01
import days/day02
import gleam/int
import gleam/io
import gleam/string
import gleeunit
import gleeunit/should
import simplifile

pub fn main() {
  gleeunit.main()
}

fn get_input(day: Int) -> List(String) {
  io.debug(drop_last([1, 2, 3]))
  let file =
    simplifile.read(
      "inputs_test/day"
      <> string.pad_start(int.to_string(day), to: 2, with: "0")
      <> ".txt",
    )
  case file {
    Ok(content) ->
      content
      |> string.split(on: "\n")
      |> drop_last()
    Error(err) ->
      io.debug(err)
      |> panic
  }
}

fn drop_last(n: List(a)) -> List(a) {
  case n {
    [_a] -> []
    [a, ..rest] -> [a, ..drop_last(rest)]
    _ -> []
  }
}

pub fn day_01_part_1_test() {
  let input = get_input(1)
  day01.day01.part1(input)
  |> should.equal(Ok(day.AdventInt(8)))
}

pub fn day_01_part_2_test() {
  let input = get_input(1)
  day01.day01.part2(input)
  |> should.equal(Ok(day.AdventInt(4)))
}

pub fn day_02_part_1_test() {
  let input = get_input(2)
  day02.day02.part1(input)
  |> should.equal(Ok(day.AdventString("1985")))
}

pub fn day_02_part_2_test() {
  let input = get_input(2)
  day02.day02.part2(input)
  |> should.equal(Ok(day.AdventString("5DB3")))
}
