package demo.page.grid

import io.github.shijianjs.ktjs.aggrid.AllCommunityModule
import io.github.shijianjs.ktjs.aggrid.api.GridApi
import io.github.shijianjs.ktjs.aggrid.createGrid
import io.github.shijianjs.ktjs.aggrid.entities.ArrayDoubleOrBoolean
import io.github.shijianjs.ktjs.aggrid.entities.ColDef
import io.github.shijianjs.ktjs.aggrid.entities.GridOptions
import io.github.shijianjs.ktjs.aggrid.entities.LocaleText
import io.github.shijianjs.ktjs.aggrid.entities.ThemeOrStaticCssThemeOrString
import io.github.shijianjs.ktjs.aggrid.interfaces.Module
import io.github.shijianjs.ktjs.aggrid.interfaces.RowDataTransaction
import io.github.shijianjs.ktjs.aggrid.locale.AG_GRID_LOCALE_EN_US
import io.github.shijianjs.ktjs.aggrid.locale.AG_GRID_LOCALE_ZH_CN
import io.github.shijianjs.ktjs.aggrid.modules.moduleRegistryStatics
import io.github.shijianjs.ktjs.aggrid.theming.parts.theme.themeQuartz
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Grid
import io.github.shijianjs.ktjs.demo.page.Readout
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataActionAttr
import io.github.shijianjs.ktjs.demo.marker.dataStatusAttr
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.button.ButtonElement
import js.objects.unsafeJso
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import web.animations.requestAnimationFrame
import web.cssom.px
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLElement
import web.html.HtmlTagName
import demo.dataDisplayedAttr
import demo.dataGridAttr
import demo.dataPageAttr
import demo.dataPagesAttr
import demo.dataRowsAttr

/** A row of the demo grid. Upstream row data is untyped, so this is only a Kotlin-side shape. */
private external interface Car {
    var make: String
    var model: String
    var price: Double
    var rating: Double
}
internal class GridPage : DemoPage() {

    /** The strings the column headers and the readout use; kept in step with the switch. */
    private var api: GridApi? = null

    private val rows = initialRows()

    /** Counts the rows the toolbar added, so a click is visible even when the grid looks alike. */
    private var added = 0

    private val host: HTMLElement = HtmlTagName.div {
        dataGridAttr.value = true
        inlineStyle.apply {
            height = 520.px
        }
    }

    /** Rows and page: one line under the toolbar, marked for the e2e suite. */
    private val status = Readout.NAME { show() }

    /** One button per action, each tagged so the end-to-end suite can address it by name. */
    private val buttons: List<ButtonElement> = ACTIONS.map { action ->
        VaadinTagName.button { dataActionAttr.value = action.id }
    }

    init {
        // AG Grid 33+ is modular: an unregistered capability is simply absent, and nothing complains.
        moduleRegistryStatics.registerModules(arrayOf<Module>(AllCommunityModule))

        val section = SectionBlock.NAME { show() }
        GridTexts.translations.bind(section.heading) { textContent = it.gridHeading }
        GridTexts.translations.bind(section.hint) { textContent = it.hint }
        section.body.append(
            Grid.NAME { show(150); add(*buttons.toTypedArray()) },
            status.root,
            ExampleBox.NAME { add(host) },
        )

        body.append(section.root)
        status.root.dataStatusAttr.value = true

        buttons.forEachIndexed { index, button ->
            val action = ACTIONS[index]
            button.clickEvent.addHandler {
                val target = api ?: return@addHandler
                action.run(this, target)
            }
        }

        createOnceMounted()
        GridTexts.translations {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
            buttons.forEachIndexed { index, button ->
                button.textContent = copy.labels.getOrElse(index) { "" }
            }
            // AG Grid takes its locale at creation: `setGridOption("localeText", …)` reaches the headers,
            // but the pager is a component that only re-renders when its own options change, and forcing
            // it leaves the page numbers blank. So the grid is recreated — the strings are right in one
            // frame, at the cost of the sort and filter the user had set up. The rows, the page size and
            // the column definitions are the page's own state and survive.
            api?.destroy()
            api = null
            host.replaceChildren()
            createOnceMounted()
        }
    }

    /**
     * Creates the grid as soon as the host is in the document *and* laid out.
     *
     * A grid created while the page is still being attached measures a zero-width viewport and lays
     * its columns out against that; the browser does not redo it afterwards.
     */
    private fun createOnceMounted() {
        if (api != null) return
        if (!host.isConnected || host.clientWidth < 200) {
            requestAnimationFrame { _ -> createOnceMounted() }
            return
        }
        api = createGrid(host, options(), null)
        refresh(api!!)
    }

    private fun column(field: String, header: String): ColDef = unsafeJso<ColDef> {
        this.field = field
        headerName = header
        sortable = true
        filter = true
        resizable = true
    }

    private fun columns(): Array<JsAny> = arrayOf(
        column("make", GridTexts.translations.current.columnMake),
        column("model", GridTexts.translations.current.columnModel),
        column("price", GridTexts.translations.current.columnPrice),
        column("rating", GridTexts.translations.current.columnRating),
    )

    private fun options(): GridOptions = unsafeJso<GridOptions> {
        columnDefs = columns()
        rowData = Array<JsAny>(rows.size) { rows[it] }
        defaultColDef = unsafeJso<ColDef> {
            flex = 1.0
        }
        pagination = true
        paginationPageSize = 5.0
        // AG Grid 37 defaults the selector to `true`, whose options are [20, 50, 100]. When the current
        // page size is not in that list the pager adds and selects an empty option, so the selector reads
        // blank; listing 5 here keeps the shown value in step with the rows on the page.
        paginationPageSizeSelector = ArrayDoubleOrBoolean(arrayOf(5.0, 10.0, 20.0))
        localeText = GridTexts.translations.current.locale
        theme = ThemeOrStaticCssThemeOrString(themeQuartz)
        animateRows = true
    }

    /** Adds one row after the sample set; the model name makes the new row identifiable. */
    fun addRow(api: GridApi) {
        added += 1
        val row = car("Nissan", "Note #$added", 25000.0 + added * 100.0, 4.0)
        rows.add(row)
        api.applyTransaction(unsafeJso<RowDataTransaction> {
            add = arrayOf<JsAny>(row)
        })
        refresh(api)
    }

    /** Removes the last row the page knows about; the sample set itself is left alone. */
    fun removeRow(api: GridApi) {
        if (rows.size <= 1) return
        val row = rows.removeAt(rows.lastIndex)
        api.applyTransaction(unsafeJso<RowDataTransaction> {
            remove = arrayOf<JsAny>(row)
        })
        refresh(api)
    }

    /** Re-reads the grid: how many rows it displays and which page it is on. */
    fun refresh(api: GridApi) {
        val displayed = api.getDisplayedRowCount().toInt()
        val pageNumber = api.paginationGetCurrentPage().toInt() + 1
        val pages = api.paginationGetTotalPages().toInt()
        status.set("${GridTexts.translations.current.rows}: ${rows.size} · ${GridTexts.translations.current.page}: $pageNumber/$pages")
        status.root.dataRowsAttr.value = rows.size
        status.root.dataDisplayedAttr.value = displayed
        status.root.dataPageAttr.value = pageNumber
        status.root.dataPagesAttr.value = pages
    }

    companion object : GridPageDefaultReference() {

    private fun car(make: String, model: String, price: Double, rating: Double): Car = unsafeJso<Car> {
        this.make = make
        this.model = model
        this.price = price
        this.rating = rating
    }


    private fun initialRows(): MutableList<Car> = mutableListOf(
        car("Toyota", "Corolla", 32000.0, 4.3),
        car("Ford", "Mondeo", 35000.0, 4.1),
        car("Porsche", "Boxster", 72000.0, 4.7),
        car("Honda", "Civic", 29000.0, 4.4),
        car("BMW", "M3", 68000.0, 4.6),
        car("Volkswagen", "Golf", 27000.0, 4.2),
        car("Mazda", "MX-5", 31000.0, 4.5),
    )


    private val ACTIONS: List<Action> = listOf(
        Action("add") { page, api -> page.addRow(api) },
        Action("remove") { page, api -> page.removeRow(api) },
        Action("previous") { page, api -> api.paginationGoToPreviousPage(); page.refresh(api) },
        Action("next") { page, api -> api.paginationGoToNextPage(); page.refresh(api) },
    )

    /**
     * The grid page: a toolbar, the live grid, and a readout of how many rows it holds and which page it
     * shows.
     *
     * AG Grid paints itself: its theming is a JavaScript value (`themeQuartz`), not a stylesheet, so the
     * page re-hosts nothing. The host only needs a definite height, because the grid sizes its viewport
     * from the element it was created on.
     */
    }
}
