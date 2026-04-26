package server.command;

import common.command.Request;
import common.response.Response;

public class HelpCommand implements Command {
    private final CommandRegistry registry;

    public HelpCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Response execute(Request request) {
        StringBuilder sb = new StringBuilder();
        sb.append("Доступные команды:\n");
        sb.append("  help                           - показать справку\n");
        sb.append("  info                           - информация о коллекции\n");
        sb.append("  show                           - показать все продукты\n");
        sb.append("  add                            - добавить продукт\n");
        sb.append("  update <id>                    - обновить продукт\n");
        sb.append("  remove_by_id <id>              - удалить по ID\n");
        sb.append("  clear                          - очистить коллекцию\n");
        sb.append("  add_if_max                     - добавить если больше максимального\n");
        sb.append("  add_if_min                     - добавить если меньше минимального\n");
        sb.append("  remove_greater                 - удалить все больше заданного\n");
        sb.append("  filter_by_manufacturer <name>  - фильтр по производителю\n");
        sb.append("  print_descending               - вывести в обратном порядке\n");
        sb.append("  print_unique_manufacture_cost  - уникальные стоимости\n");
        sb.append("  execute_script <file>          - выполнить скрипт\n");
        sb.append("  exit                           - выход");
        return Response.success(sb.toString());
    }

    @Override
    public String getDescription() { return "показать справку"; }

    @Override
    public String getName() { return "help"; }
}