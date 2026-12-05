import argv
import day
import days/day01
import days/day02
import gleam/int
import gleam/io
import gleam/list
import gleam/result
import gleam/string
import simplifile

const days: List(day.Day) = [day01.day01, day02.day02]

pub fn main() {
  use number <- result.try(get_day_number())
  use day <- result.try(get_day(number))

  case run(day) {
    Ok(#(p1, p2)) -> print_results(number, p1, p2) |> Ok()
    Error(err) -> io.debug(err) |> Error()
  }
}

fn print_results(day: Int, p1: day.AdventResult, p2: day.AdventResult) {
  io.print(
    "Running Day "
    <> int.to_string(day)
    <> "\n\tPart 1:"
    <> result_to_string(p1)
    <> "\n\tPart 2:"
    <> result_to_string(p2)
    <> "\n",
  )
}

fn result_to_string(result: day.AdventResult) {
  case result {
    day.AdventInt(x) -> int.to_string(x)
    day.AdventString(x) -> x
  }
}

fn get_day_number() {
  case argv.load().arguments {
    ["day", number] -> int.parse(number)
    _ -> Error(Nil)
  }
}

fn get_day(number: Int) -> Result(day.Day, Nil) {
  days
  |> list.filter(fn(day) { day.number == number })
  |> list.first()
}

fn get_input(day: Int) -> List(String) {
  let file =
    simplifile.read(
      "inputs/day"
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

fn run(day: day.Day) -> Result(#(day.AdventResult, day.AdventResult), Nil) {
  let input = get_input(day.number)

  use p1 <- result.try(day.part1(input))
  use p2 <- result.try(day.part2(input))
  Ok(#(p1, p2))
}
