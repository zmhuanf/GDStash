/*
 * Decompiled with CFR 0.152.
 */
package org.gdstash.quest;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import org.gdstash.file.GDReader;
import org.gdstash.quest.GDQuestTask;

public class GDQuestTaskList {
    private List<GDQuestTask> tasks = new LinkedList<GDQuestTask>();

    public void read() throws IOException {
        int val = 0;
        this.tasks.clear();
        val = GDReader.readEncInt(true);
        for (int i = 0; i < val; ++i) {
            GDQuestTask task = new GDQuestTask();
            task.read();
            this.tasks.add(task);
        }
    }
}

