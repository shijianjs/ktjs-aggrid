package demo

import io.github.shijianjs.ktjs.dom.attribute.Attribute
import io.github.shijianjs.ktjs.dom.attribute.dataBooleanAttribute
import io.github.shijianjs.ktjs.dom.attribute.dataIntAttribute
import web.html.HTMLElement

/**
 * The `data-*` hooks this demo writes, each declared once.
 *
 * A `dataset["name"]` call site spells the name again, where a typo compiles and silently
 * selects nothing. Here the name exists once and the call site is a typed assignment.
 */

/** How many rows are currently displayed. */
val HTMLElement.dataDisplayedAttr: Attribute<Int>
    get() = dataIntAttribute("displayed")

/** Marks the element the grid is mounted into. */
val HTMLElement.dataGridAttr: Attribute<Boolean>
    get() = dataBooleanAttribute("grid")

/** The current page number. */
val HTMLElement.dataPageAttr: Attribute<Int>
    get() = dataIntAttribute("page")

/** How many pages there are. */
val HTMLElement.dataPagesAttr: Attribute<Int>
    get() = dataIntAttribute("pages")

/** How many rows the table holds. */
val HTMLElement.dataRowsAttr: Attribute<Int>
    get() = dataIntAttribute("rows")
