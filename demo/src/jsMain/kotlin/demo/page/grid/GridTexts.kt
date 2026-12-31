package demo.page.grid

import io.github.shijianjs.ktjs.aggrid.entities.LocaleText
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.aggrid.locale.AG_GRID_LOCALE_EN_US
import io.github.shijianjs.ktjs.aggrid.locale.AG_GRID_LOCALE_ZH_CN
import io.github.shijianjs.ktjs.dom.i18n.Langs

/** Every string this page shows, in one language. */
internal class GridTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val gridHeading: String,
    val hint: String,
    /** The toolbar labels, in the order of [ACTIONS]. */
    val labels: List<String>,
    val columnMake: String,
    val columnModel: String,
    val columnPrice: String,
    val columnRating: String,
    val rows: String,
    val page: String,
    val locale: LocaleText,
) : Localized {

    companion object {

    private val gridEnglish: GridTexts = GridTexts(
        i18nLang = Langs.EN,
        title = "Grid",
        summary = "The real AG Grid Community engine behind the wrapper: sort a column by its header, filter it " +
            "from the menu, and page through the rows while the toolbar drives the same grid through " +
            "`applyTransaction` and `paginationGoToNextPage`.",
        gridHeading = "Live grid",
        hint = "Everything below is the wrapper's API: `createGrid`, `applyTransaction`, `setGridOption` and the " +
            "pagination calls.",
        labels = listOf("Add row", "Remove row", "Previous page", "Next page"),
        columnMake = "Make",
        columnModel = "Model",
        columnPrice = "Price",
        columnRating = "Rating",
        rows = "Rows",
        page = "Page",
        locale = AG_GRID_LOCALE_EN_US.unsafeCast<LocaleText>(),
    )


    private val gridChinese: GridTexts = GridTexts(
        i18nLang = Langs.ZH_HANS,
        title = "表格",
        summary = "封装背后的真实 AG Grid 社区版引擎：点表头排序、从菜单里筛选、翻页，工具栏则通过 " +
            "`applyTransaction` 与 `paginationGoToNextPage` 操作同一张表。",
        gridHeading = "实时表格",
        hint = "下面的一切都来自 wrapper 的 API：`createGrid`、`applyTransaction`、`setGridOption` 以及分页那几个调用。",
        labels = listOf("新增一行", "删除一行", "上一页", "下一页"),
        columnMake = "厂商",
        columnModel = "车型",
        columnPrice = "价格",
        columnRating = "评分",
        rows = "行数",
        page = "页码",
        locale = AG_GRID_LOCALE_ZH_CN.unsafeCast<LocaleText>(),
    )


    val translations: Translations<GridTexts> = Translations(gridEnglish, gridChinese)
    }
}
